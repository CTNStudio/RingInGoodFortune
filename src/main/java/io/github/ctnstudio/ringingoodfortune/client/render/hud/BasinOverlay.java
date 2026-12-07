package io.github.ctnstudio.ringingoodfortune.client.render.hud;

import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BasinOverlay {
    private static final float TOP_OCCLUSION_RATIO = 0.36F;
    private static final float SIDE_OCCLUSION_RATIO = 0.12F;
    private static final int RIM_BEVEL_HEIGHT = 4;
    private static final int RIM_SHADOW_HEIGHT = 2;
    private static final int RIM_VIGNETTE_HEIGHT = 14;

    private BasinOverlay() {}

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }

        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean isBasin = head.is(ModItems.IRON_BASIN.get());
        boolean isBucket = head.is(Items.BUCKET);
        if (!isBasin && !isBucket) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int topHeight = Math.round(height * TOP_OCCLUSION_RATIO);
        int sideWidth = Math.round(width * SIDE_OCCLUSION_RATIO);

        int metalBody = isBasin ? 0xF223272D : 0xF02E343C;
        int metalSide = isBasin ? 0xE620242A : 0xE42B3038;
        int rimBevel = isBasin ? 0xE857606B : 0xE86C7785;
        int rimHighlight = isBasin ? 0xCC7C8794 : 0xCC95A1B0;
        int rimShadow = 0xF514171B;

        graphics.fill(0, 0, width, topHeight, metalBody);
        graphics.fill(0, topHeight - RIM_BEVEL_HEIGHT - RIM_SHADOW_HEIGHT, width,
                topHeight - RIM_SHADOW_HEIGHT, rimBevel);
        graphics.fill(0, topHeight - RIM_BEVEL_HEIGHT - RIM_SHADOW_HEIGHT, width,
                topHeight - RIM_BEVEL_HEIGHT - RIM_SHADOW_HEIGHT + 1, rimHighlight);
        graphics.fill(0, topHeight - RIM_SHADOW_HEIGHT, width, topHeight, rimShadow);
        graphics.fillGradient(sideWidth, topHeight, width - sideWidth, topHeight + RIM_VIGNETTE_HEIGHT,
                0x7814171B, 0x0014171B);

        graphics.fill(0, topHeight, sideWidth, height, metalSide);
        graphics.fill(sideWidth - 2, topHeight, sideWidth, height, rimBevel);

        graphics.fill(width - sideWidth, topHeight, width, height, metalSide);
        graphics.fill(width - sideWidth, topHeight, width - sideWidth + 2, height, rimBevel);
    }
}
