package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Quaternionf;
import top.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class PhysicsItemRenderer extends EntityRenderer<PhysicsItemEntity, PhysicsItemRenderer.State> {
	private final ItemModelResolver itemModelResolver;

	public PhysicsItemRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
		this.shadowRadius = 0.15F;
		this.shadowStrength = 0.75F;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(PhysicsItemEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.extractItemGroupRenderState(entity, entity.getItem(), itemModelResolver);
		state.pivotY = (float) EntityContactBoxes.pivotY(entity);
		state.rotation = EntityContactBoxes.rotation(entity, partialTick);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.item.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(0.0, state.pivotY, 0.0);
			poseStack.mulPose(state.rotation);
			poseStack.scale(1.15F, 1.15F, 1.15F);
			state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
			poseStack.popPose();
		}
		super.submit(state, poseStack, collector, camera);
	}

	public static final class State extends ItemClusterRenderState {
		private float pivotY;
		private Quaternionf rotation = new Quaternionf();
	}
}
