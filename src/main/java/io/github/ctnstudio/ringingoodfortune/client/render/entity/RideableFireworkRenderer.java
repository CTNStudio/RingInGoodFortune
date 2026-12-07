package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

public class RideableFireworkRenderer extends EntityRenderer<RideableFireworkEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public RideableFireworkRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(RideableFireworkEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        if (entity.isIgnited() && entity.getFuseTicks() > 0) {
            float progress = 1.0F - (entity.getFuseTicks() - partialTick) / (float) RideableFireworkEntity.DEFAULT_FUSE_TICKS;
            float intensity = 0.025F + 0.035F * Mth.clamp(progress, 0.0F, 1.0F);
            float time = entity.tickCount + partialTick;
            poseStack.translate(Math.sin(time * 2.7) * intensity, 0.0, Math.cos(time * 3.1) * intensity);
        }
        double pivot = EntityContactBoxes.pivotY(entity);
        poseStack.translate(0.0, pivot + EntityContactBoxes.renderOffsetY(entity, partialTick), 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(entity, partialTick));
        poseStack.translate(-0.5, -pivot, -0.5);
        blockRenderer.renderSingleBlock(ModBlocks.BIG_FIREWORK.get().defaultBlockState(),
                poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(RideableFireworkEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
