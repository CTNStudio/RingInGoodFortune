package top.ctnstudio.ringingoodfortune.client.render.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import top.ctnstudio.ringingoodfortune.client.decoration.BasinHeadwear;

public final class BasinOverlay {
	public static int maskHeight(BasinHeadwear headwear, int screenHeight) {
		return Math.round(screenHeight * (headwear == BasinHeadwear.BUCKET ? 0.45F : 0.40F));
	}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		var player = minecraft.player;
		if (player == null || minecraft.screen != null || minecraft.getCameraEntity() != player
				|| !minecraft.options.getCameraType().isFirstPerson()) return;
		BasinHeadwear headwear = BasinHeadwear.of(player.getItemBySlot(EquipmentSlot.HEAD));
		if (headwear == null) return;

		int width = graphics.guiWidth();
		int bottom = maskHeight(headwear, graphics.guiHeight());
		int rim = bottom / 3;
		int middle = bottom * 2 / 3;
		graphics.fillGradient(0, 0, width, rim, 0xFF000000, 0xF0000000);
		graphics.fillGradient(0, rim, width, middle, 0xF0000000, 0x80000000);
		graphics.fillGradient(0, middle, width, bottom, 0x80000000, 0x00000000);
	}
}
