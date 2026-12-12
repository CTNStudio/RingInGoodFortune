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
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;

public class ThrownSnapCrackerRenderer extends EntityRenderer<ThrownSnapCracker, ThrownSnapCrackerRenderer.State> {
	private final ItemModelResolver itemModelResolver;

	public ThrownSnapCrackerRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
		this.shadowRadius = 0.15F;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ThrownSnapCracker entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.extractItemGroupRenderState(entity, entity.getItem(), itemModelResolver);
		state.rotation = entity.getFlightRotation(partialTick);
		state.heightOffset = (float) (entity.getBoundingBox().getYsize() * 0.5);
		state.widthScale = entity.getBbWidth();
		state.heightScale = entity.getBbHeight();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.item.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(0.0, state.heightOffset, 0.0);
			poseStack.mulPose(state.rotation);
			poseStack.scale(state.widthScale, state.heightScale, state.widthScale);
			state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
			poseStack.popPose();
		}
		super.submit(state, poseStack, collector, camera);
	}

	public static final class State extends ItemClusterRenderState {
		private Quaternionf rotation = new Quaternionf();
		private float heightOffset;
		private float widthScale = 1.0F;
		private float heightScale = 1.0F;
	}
}
