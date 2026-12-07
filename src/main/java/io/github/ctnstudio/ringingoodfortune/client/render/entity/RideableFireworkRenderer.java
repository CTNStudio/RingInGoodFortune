package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

public class RideableFireworkRenderer extends EntityRenderer<RideableFireworkEntity> {
    private static final double CENTER_Y = 0.46875;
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
        poseStack.translate(0.0, CENTER_Y, 0.0);
        float rotX = entity.getRenderRotX(partialTick);
        float rotY = entity.getRenderRotY(partialTick);
        float rotZ = entity.getRenderRotZ(partialTick);
        if (rotY != 0.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(rotY));
        }
        if (rotX != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(rotX));
        }
        if (rotZ != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(rotZ));
        }
        poseStack.translate(-0.5, -CENTER_Y, -0.5);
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
