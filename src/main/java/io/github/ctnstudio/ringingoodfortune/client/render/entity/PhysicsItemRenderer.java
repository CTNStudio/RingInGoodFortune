package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class PhysicsItemRenderer extends EntityRenderer<PhysicsItemEntity> {
    private final ItemRenderer itemRenderer;

    public PhysicsItemRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    @Override
    public void render(PhysicsItemEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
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
    public ResourceLocation getTextureLocation(PhysicsItemEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
