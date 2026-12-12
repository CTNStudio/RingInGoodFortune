package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public class RideableFireworkRenderer extends GeoEntityRenderer<RideableFireworkEntity, RigEntityRenderState> {
	public RideableFireworkRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("big_firework"));
		this.shadowRadius = 0.4F;
	}

	@Override
	public @org.jetbrains.annotations.Nullable net.minecraft.client.renderer.rendertype.RenderType getRenderType(
			RigEntityRenderState state, net.minecraft.resources.Identifier texture) {
		return PreviewRendering.renderType(state, texture);
	}

	@Override
	public RigEntityRenderState createRenderState(RideableFireworkEntity animatable, Void relatedObject) {
		return new RigEntityRenderState();
	}

	@Override
	public void extractRenderState(RideableFireworkEntity entity, RigEntityRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.addGeckolibData(RigEntityRenderState.PIVOT_Y, EntityContactBoxes.pivotY(entity));
		state.addGeckolibData(RigEntityRenderState.ROTATION, EntityContactBoxes.rotation(entity, partialTick));
		float shakeX = 0.0F;
		float shakeZ = 0.0F;
		if (entity.isIgnited() && entity.getFuseTicks() > 0) {
			float progress = 1.0F - (entity.getFuseTicks() - partialTick)
					/ (float) RideableFireworkEntity.DEFAULT_FUSE_TICKS;
			float intensity = 0.025F + 0.035F * Mth.clamp(progress, 0.0F, 1.0F);
			float time = entity.tickCount + partialTick;
			shakeX = (float) (Math.sin(time * 2.7) * intensity);
			shakeZ = (float) (Math.cos(time * 3.1) * intensity);
		}
		state.addGeckolibData(RigEntityRenderState.SHAKE_X, shakeX);
		state.addGeckolibData(RigEntityRenderState.SHAKE_Z, shakeZ);
	}

	@Override
	protected void applyRotations(RenderPassInfo<RigEntityRenderState> renderPassInfo,
			PoseStack poseStack, float nativeScale) {
		RigEntityRenderState state = renderPassInfo.renderState();
		Double pivot = state.getGeckolibData(RigEntityRenderState.PIVOT_Y);
		org.joml.Quaternionf rotation = state.getGeckolibData(RigEntityRenderState.ROTATION);
		if (pivot == null || rotation == null) {
			return;
		}
		Float shakeX = state.getGeckolibData(RigEntityRenderState.SHAKE_X);
		Float shakeZ = state.getGeckolibData(RigEntityRenderState.SHAKE_Z);
		if (shakeX != null && shakeZ != null) {
			poseStack.translate(shakeX, 0.0, shakeZ);
		}
		poseStack.translate(0.0, pivot, 0.0);
		poseStack.mulPose(rotation);
		poseStack.translate(0.0, -pivot, 0.0);
	}
}
