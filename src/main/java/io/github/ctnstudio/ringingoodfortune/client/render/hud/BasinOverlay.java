package io.github.ctnstudio.ringingoodfortune.client.render.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BasinOverlay {
    private static final ResourceLocation IRON_BASIN_BLUR =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/misc/iron_basin_blur.png");
    private static final ResourceLocation IRON_BUCKET_BLUR =
            ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "textures/misc/iron_bucket_blur.png");

    private BasinOverlay() {}

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }

        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        ResourceLocation texture;
        if (head.is(ModItems.IRON_BASIN.get())) {
            texture = IRON_BASIN_BLUR;
        } else if (head.is(Items.BUCKET)) {
            texture = IRON_BUCKET_BLUR;
        } else {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(texture, 0, 0, -90, 0.0F, 0.0F, width, height, width, height);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
