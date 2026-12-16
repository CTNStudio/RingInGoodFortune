package top.ctnstudio.yearecho.client.render.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import top.ctnstudio.yearecho.client.decoration.BasinHeadwear;

public final class BasinOverlay {
	private static final Identifier PUMPKIN_BLUR = Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");

	public static int solidHeight(BasinHeadwear headwear, int screenHeight) {
		return Math.round(screenHeight * (headwear == BasinHeadwear.BUCKET ? 0.40F : 0.26F));
	}

	public static int fadeHeight(int screenHeight) {
		return Math.round(screenHeight * 0.20F);
	}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		var player = minecraft.player;
		if (player == null || minecraft.screen != null || minecraft.getCameraEntity() != player
				|| !minecraft.options.getCameraType().isFirstPerson()) return;
		BasinHeadwear headwear = BasinHeadwear.of(player.getItemBySlot(EquipmentSlot.HEAD));
		if (headwear == null) return;

		int width = graphics.guiWidth();
		int solid = solidHeight(headwear, graphics.guiHeight());
		int fade = fadeHeight(graphics.guiHeight());
		graphics.fill(0, 0, width, solid, 0xFF000000);
		graphics.blit(RenderPipelines.GUI_TEXTURED, PUMPKIN_BLUR, 0, solid, 79.0F, 13.0F, width, fade, 4, 40, 256, 256);
	}
}
