package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public class FestivalFireworkRenderer extends GeoEntityRenderer<FestivalFireworkEntity, RigEntityRenderState> {
	public FestivalFireworkRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("festival_firework"));
		this.shadowRadius = 0.25F;
	}

	@Override
	public @org.jetbrains.annotations.Nullable net.minecraft.client.renderer.rendertype.RenderType getRenderType(
			RigEntityRenderState state, net.minecraft.resources.Identifier texture) {
		return PreviewRendering.renderType(state, texture);
	}

	@Override
	public RigEntityRenderState createRenderState(FestivalFireworkEntity animatable, Void relatedObject) {
		return new RigEntityRenderState();
	}

	@Override
	public void extractRenderState(FestivalFireworkEntity entity, RigEntityRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.addGeckolibData(RigEntityRenderState.PIVOT_Y, EntityContactBoxes.pivotY(entity));
		state.addGeckolibData(RigEntityRenderState.ROTATION, EntityContactBoxes.rotation(entity, partialTick));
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
		poseStack.translate(0.0, pivot, 0.0);
		poseStack.mulPose(rotation);
		poseStack.translate(0.0, -pivot, 0.0);
	}
}
