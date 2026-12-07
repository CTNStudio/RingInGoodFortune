package io.github.ctnstudio.ringingoodfortune.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FlyingBasinRenderer extends EntityRenderer<FlyingBasinEntity> {
    private static final ItemStack BUCKET_STACK = new ItemStack(Items.BUCKET);
    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public FlyingBasinRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(FlyingBasinEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        double pivotY = EntityContactBoxes.pivotY(entity);
        poseStack.translate(0.0, pivotY + EntityContactBoxes.renderOffsetY(entity, partialTick), 0.0);
        poseStack.mulPose(EntityContactBoxes.rotation(entity, partialTick));

        if (entity.isBucket()) {
            poseStack.scale(1.15F, 1.15F, 1.15F);
            itemRenderer.renderStatic(BUCKET_STACK, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    poseStack, buffer, entity.level(), entity.getId());
        } else {
            poseStack.translate(-0.5, -pivotY, -0.5);
            blockRenderer.renderSingleBlock(ModBlocks.IRON_BASIN.get().defaultBlockState(),
                    poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(FlyingBasinEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
