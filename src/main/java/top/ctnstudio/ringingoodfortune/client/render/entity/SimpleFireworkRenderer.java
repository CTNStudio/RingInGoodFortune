package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import top.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class SimpleFireworkRenderer
		extends GeoEntityRenderer<SimpleFireworkEntity, RigEntityRenderState> {
	private static final String CRACKER_BONE_PREFIX = "cracker_";

	public SimpleFireworkRenderer(EntityRendererProvider.Context context, Kind kind) {
		super(context, new SimpleGeoModel<>(kind.getSerializedName()));
		this.shadowRadius = 0.22F;
	}

	@Override
	public @org.jetbrains.annotations.Nullable net.minecraft.client.renderer.rendertype.RenderType getRenderType(
			RigEntityRenderState state, net.minecraft.resources.Identifier texture) {
		return PreviewRendering.renderType(state, texture);
	}

	@Override
	public RigEntityRenderState createRenderState(SimpleFireworkEntity animatable, Void relatedObject) {
		return new RigEntityRenderState();
	}

	@Override
	public void extractRenderState(SimpleFireworkEntity entity, RigEntityRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.addGeckolibData(RigEntityRenderState.PIVOT_Y, EntityContactBoxes.pivotY(entity));
		state.addGeckolibData(RigEntityRenderState.ROTATION, EntityContactBoxes.rotation(entity, partialTick));
		state.addGeckolibData(RigEntityRenderState.POPPED_COUNT, entity.getPoppedCount());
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

	@Override
	public void adjustModelBonesForRender(RenderPassInfo<RigEntityRenderState> renderPassInfo,
			BoneSnapshots snapshots) {
		RigEntityRenderState state = renderPassInfo.renderState();
		Integer popped = state.getGeckolibData(RigEntityRenderState.POPPED_COUNT);
		if (popped == null) {
			return;
		}
		for (int index = 0; index < SimpleFireworkEntity.STRING_CRACKER_COUNT; index++) {
			final int boneIndex = index;
			final int poppedCount = popped;
			snapshots.ifPresent(CRACKER_BONE_PREFIX + boneIndex,
					snapshot -> snapshot.skipRender(boneIndex < poppedCount)
							.skipChildrenRender(boneIndex < poppedCount));
		}
	}
}
