package io.github.ctnstudio.ringingoodfortune.client.render.hud;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BasinOverlay {
	private static final Identifier IRON_BASIN_BLUR = RingInGoodFortune.identifier("textures/misc/iron_basin_blur.png");
	private static final Identifier IRON_BUCKET_BLUR = RingInGoodFortune.identifier("textures/misc/iron_bucket_blur.png");

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		if (player == null || !minecraft.options.getCameraType().isFirstPerson()) {
			return;
		}

		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
		Identifier texture;
		if (head.is(ModItems.IRON_BASIN.get())) {
			texture = IRON_BASIN_BLUR;
		} else if (head.is(Items.BUCKET)) {
			texture = IRON_BUCKET_BLUR;
		} else {
			return;
		}

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();

		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F,
				width, height, width, height);
	}
}
