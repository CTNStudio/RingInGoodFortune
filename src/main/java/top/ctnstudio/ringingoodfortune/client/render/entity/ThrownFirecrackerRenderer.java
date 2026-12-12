package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

public class ThrownFirecrackerRenderer
		extends GeoEntityRenderer<ThrownFirecracker, RigEntityRenderState> {
	private static final Identifier MATCH_MODEL = ModGeoResources.model("match_cracker");
	private static final Identifier MATCH_TEXTURE = ModGeoResources.texture("match_cracker");
	private static final Identifier WATER_TEXTURE = ModGeoResources.texture("water_firecracker");

	public ThrownFirecrackerRenderer(EntityRendererProvider.Context context) {
		super(context, new ThrownFirecrackerGeoModel());
		this.shadowRadius = 0.15F;
	}

	@Override
	public @org.jetbrains.annotations.Nullable net.minecraft.client.renderer.rendertype.RenderType getRenderType(
			RigEntityRenderState state, net.minecraft.resources.Identifier texture) {
		return PreviewRendering.renderType(state, texture);
	}

	@Override
	public RigEntityRenderState createRenderState(ThrownFirecracker animatable, Void relatedObject) {
		return new RigEntityRenderState();
	}

	@Override
	public void extractRenderState(ThrownFirecracker entity, RigEntityRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.addGeckolibData(RigEntityRenderState.PIVOT_Y, EntityContactBoxes.pivotY(entity));
		state.addGeckolibData(RigEntityRenderState.ROTATION, EntityContactBoxes.rotation(entity, partialTick));
		state.addGeckolibData(RigEntityRenderState.MODEL_IS_MATCH, entity.isMatchCracker());
		state.addGeckolibData(RigEntityRenderState.MODEL_IS_WATER,
				FirecrackerWaterproof.isFloating(entity.getItem()));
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

	private static final class ThrownFirecrackerGeoModel extends GeoModel<ThrownFirecracker> {
		@Override
		public Identifier getModelResource(GeoRenderState renderState) {
			return Boolean.TRUE.equals(renderState.getGeckolibData(RigEntityRenderState.MODEL_IS_MATCH))
					? MATCH_MODEL : ModGeoResources.model("firecracker");
		}

		@Override
		public Identifier getTextureResource(GeoRenderState renderState) {
			if (Boolean.TRUE.equals(renderState.getGeckolibData(RigEntityRenderState.MODEL_IS_WATER))) {
				return WATER_TEXTURE;
			}
			return Boolean.TRUE.equals(renderState.getGeckolibData(RigEntityRenderState.MODEL_IS_MATCH))
					? MATCH_TEXTURE : ModGeoResources.texture("firecracker");
		}

		@Override
		public Identifier getAnimationResource(ThrownFirecracker animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
