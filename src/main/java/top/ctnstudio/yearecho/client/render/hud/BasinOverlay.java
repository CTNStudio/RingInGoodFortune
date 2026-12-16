package top.ctnstudio.yearecho.client.render.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import top.ctnstudio.yearecho.client.decoration.BasinHeadwear;

public final class BasinOverlay {
	private static final ResourceLocation PUMPKIN_BLUR = ResourceLocation.withDefaultNamespace("textures/misc/pumpkinblur.png");

	public static int maskHeight(BasinHeadwear headwear, int screenHeight) {
		return Math.round(screenHeight * (headwear == BasinHeadwear.BUCKET ? 0.45F : 0.40F));
	}

	public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		var player = minecraft.player;
		if (player == null || minecraft.screen != null || minecraft.getCameraEntity() != player
				|| !minecraft.options.getCameraType().isFirstPerson()) return;
		BasinHeadwear headwear = BasinHeadwear.of(player.getItemBySlot(EquipmentSlot.HEAD));
		if (headwear == null) return;

		int height = maskHeight(headwear, graphics.guiHeight());
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		try {
			graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
			// Sample the soft upper edge only, matching the Bedrock basin mask.
			graphics.blit(PUMPKIN_BLUR, 0, 0, graphics.guiWidth(), height, 79.0F, 0.0F, 4, 72, 256, 256);
		} finally {
			RenderSystem.disableBlend();
			RenderSystem.depthMask(true);
			RenderSystem.enableDepthTest();
		}
	}
}
