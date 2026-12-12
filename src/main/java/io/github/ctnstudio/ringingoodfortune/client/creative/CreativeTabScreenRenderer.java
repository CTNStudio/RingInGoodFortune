package io.github.ctnstudio.ringingoodfortune.client.creative;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

public final class CreativeTabScreenRenderer {
	public static void render(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
	                          GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		var state = access.ringInGoodFortune$creativeState();
		var buttons = state.buttons();
		if (buttons.isEmpty()) {
			return;
		}
		var font = Minecraft.getInstance().font;
		int hovered = controlAt(screen, state, mouseX, mouseY);
		int left = CreativeSidebar.left(screen.getLeftPos());
		int right = left + CreativeSidebar.WIDTH;
		for (int row = 0; row < buttons.size(); row++) {
			var button = buttons.get(row);
			int top = CreativeSidebar.top(screen.getTopPos(), buttons.size(), row);
			int bottom = top + CreativeSidebar.HEIGHT;
			graphics.fill(left, top, right, bottom,
					button.selected ? 0xFF83505B : hovered == row ? 0xFF684654 : 0xFF49313C);
			graphics.fill(left, bottom - 2, right, bottom, button.selected ? 0xFFFFD998 : 0xFFB78246);
			int labelLeft = left + (CreativeSidebar.WIDTH - font.width(button.label)) / 2;
			graphics.text(font, button.label, labelLeft, top + 4, 0xFFFFF4E1, true);
		}
		if (hovered >= 0) {
			graphics.setTooltipForNextFrame(font, buttons.get(hovered).tooltip, mouseX, mouseY);
		}
	}

	public static int controlAt(CreativeModeInventoryScreen screen, CreativeTabScreenState state,
	                            double mouseX, double mouseY) {
		return CreativeSidebar.hitTest(screen.getLeftPos(), screen.getTopPos(), state.buttons().size(), mouseX, mouseY);
	}
}
