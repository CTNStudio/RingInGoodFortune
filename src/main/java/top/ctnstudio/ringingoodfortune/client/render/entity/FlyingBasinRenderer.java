package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.common.resource.ModGeoResources;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public class FlyingBasinRenderer extends GeoEntityRenderer<FlyingBasinEntity, RigEntityRenderState> {
	public FlyingBasinRenderer(EntityRendererProvider.Context context) {
		super(context, new DynamicBasinModel());
		this.shadowRadius = 0.35F;
	}

	@Override
	public @org.jetbrains.annotations.Nullable net.minecraft.client.renderer.rendertype.RenderType getRenderType(
			RigEntityRenderState state, net.minecraft.resources.Identifier texture) {
		return PreviewRendering.renderType(state, texture);
	}

	@Override
	public RigEntityRenderState createRenderState(FlyingBasinEntity animatable, Void relatedObject) {
		return new RigEntityRenderState();
	}

	@Override
	public void extractRenderState(FlyingBasinEntity entity, RigEntityRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.addGeckolibData(RigEntityRenderState.PIVOT_Y, EntityContactBoxes.pivotY(entity));
		state.addGeckolibData(RigEntityRenderState.ROTATION, EntityContactBoxes.rotation(entity, partialTick));
		state.addGeckolibData(RigEntityRenderState.OFFSET_Z, EntityContactBoxes.basinOffsetZ(entity));
		state.addGeckolibData(RigEntityRenderState.SCALE, EntityContactBoxes.basinScale(entity));
		state.addGeckolibData(RigEntityRenderState.MODEL_IS_BUCKET, entity.isBucket());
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
		Double offsetZ = state.getGeckolibData(RigEntityRenderState.OFFSET_Z);
		Float scale = state.getGeckolibData(RigEntityRenderState.SCALE);
		poseStack.translate(0.0, pivot, 0.0);
		poseStack.mulPose(rotation);
		poseStack.translate(0.0, -pivot, offsetZ == null ? 0.0 : offsetZ);
		if (scale != null) {
			poseStack.scale(scale, scale, scale);
		}
	}

	private static final class DynamicBasinModel extends GeoModel<FlyingBasinEntity> {
		private static final Identifier BASIN_MODEL = ModGeoResources.model("iron_basin");
		private static final Identifier BASIN_TEXTURE = ModGeoResources.texture("iron_basin");
		private static final Identifier BUCKET_MODEL = ModGeoResources.model("iron_bucket");
		private static final Identifier BUCKET_TEXTURE = ModGeoResources.texture("iron_bucket");

		@Override
		public Identifier getModelResource(GeoRenderState renderState) {
			return Boolean.TRUE.equals(renderState.getGeckolibData(RigEntityRenderState.MODEL_IS_BUCKET))
					? BUCKET_MODEL : BASIN_MODEL;
		}

		@Override
		public Identifier getTextureResource(GeoRenderState renderState) {
			return Boolean.TRUE.equals(renderState.getGeckolibData(RigEntityRenderState.MODEL_IS_BUCKET))
					? BUCKET_TEXTURE : BASIN_TEXTURE;
		}

		@Override
		public Identifier getAnimationResource(FlyingBasinEntity animatable) {
			return SimpleGeoModel.EMPTY_ANIMATION;
		}
	}
}
