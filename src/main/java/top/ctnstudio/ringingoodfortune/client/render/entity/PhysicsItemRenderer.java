package top.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class PhysicsItemRenderer extends EntityRenderer<PhysicsItemEntity> {
	private final ItemRenderer itemRenderer;

	public PhysicsItemRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemRenderer = context.getItemRenderer();
		this.shadowRadius = 0.15F;
		this.shadowStrength = 0.75F;
	}

	@Override
	public void render(
			PhysicsItemEntity entity,
			float entityYaw,
			float partialTick,
			@NotNull PoseStack poseStack,
			@NotNull MultiBufferSource buffer,
			int packedLight) {
		ItemStack stack = entity.getItem();
		if (stack.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		double pivotY = EntityContactBoxes.pivotY(entity);
		poseStack.translate(0.0, pivotY, 0.0);
		poseStack.mulPose(EntityContactBoxes.rotation(entity, partialTick));
		poseStack.scale(1.15F, 1.15F, 1.15F);
		itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY,
				poseStack, buffer, entity.level(), entity.getId());
		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	public @NotNull ResourceLocation getTextureLocation(@NotNull PhysicsItemEntity entity) {
		return InventoryMenu.BLOCK_ATLAS;
	}
}
