package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Quaternionf;

public final class PhysicsItemRenderer extends EntityRenderer<PhysicsItemEntity, PhysicsItemRenderer.State> {
	private final ItemModelResolver models;

	public PhysicsItemRenderer(EntityRendererProvider.Context context) {
		super(context);
		models = context.getItemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(PhysicsItemEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		models.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.GROUND, entity);
		state.pivot = EntityContactBoxes.pivotY(entity);
		state.rotation.set(EntityContactBoxes.rotation(entity, partialTick));
		state.width = 1.15F;
		state.height = 1.15F;
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		poses.pushPose();
		poses.translate(0.0, state.pivot, 0.0);
		poses.mulPose(state.rotation);
		poses.scale(state.width, state.height, state.width);
		state.item.submit(poses, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poses.popPose();
		super.submit(state, poses, collector, camera);
	}

	public static final class State extends ThrownItemRenderState {
		private final Quaternionf rotation = new Quaternionf();
		private double pivot;
		private float width;
		private float height;
	}
}
