package top.ctnstudio.ringingoodfortune.client.creative;

import top.ctnstudio.ringingoodfortune.client.gui.FestivalWidgets.Tile;
import top.ctnstudio.ringingoodfortune.client.gui.FestivalWidgets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

public final class CreativeTabScreenRenderer {
	public static void render(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
	                          GuiGraphics graphics, int mouseX, int mouseY) {
		var state = access.ringInGoodFortune$creativeState();
		var buttons = state.buttons();
		if (buttons.isEmpty()) {
			return;
		}
		var font = Minecraft.getInstance().font;
		var slots = screen.getMenu().slots;
		for (int index = 0; index < Math.min(45, slots.size()); index++) {
			var slot = slots.get(index);
			var stack = slot.getItem();
			if (stack.isEmpty()) continue;
			int slotLeft = screen.getGuiLeft() + slot.x;
			int slotTop = screen.getGuiTop() + slot.y;
			boolean right = index % 9 != 8 && state.connected(stack, slots.get(index + 1).getItem());
			boolean below = index + 9 < 45 && state.connected(stack, slots.get(index + 9).getItem());
			if (right) FestivalWidgets.draw(graphics, Tile.JOIN, slotLeft + 16, slotTop, 2, 16);
			if (below) FestivalWidgets.draw(graphics, Tile.JOIN, slotLeft, slotTop + 16, 16, 2);
			if (right && below && state.connected(stack, slots.get(index + 10).getItem())) {
				FestivalWidgets.draw(graphics, Tile.JOIN, slotLeft + 16, slotTop + 16, 2, 2);
			}
		}
		int hovered = controlAt(screen, state, mouseX, mouseY);
		int width = state.sidebarWidth();
		int left = CreativeSidebar.left(screen.getGuiLeft(), width);
		for (int row = 0; row < buttons.size(); row++) {
			var button = buttons.get(row);
			int top = CreativeSidebar.top(screen.getGuiTop(), buttons.size(), row);
			FestivalWidgets.button(graphics, left, top, width, CreativeSidebar.HEIGHT, true, button.selected, hovered == row);
			int labelLeft = left + (width - font.width(button.label)) / 2;
			graphics.drawString(font, button.label, labelLeft, top + 4, FestivalWidgets.WHITE, true);
		}
		if (hovered >= 0) {
			graphics.renderTooltip(font, buttons.get(hovered).tooltip, mouseX, mouseY);
		}
	}

	public static void markers(CreativeModeInventoryScreen screen, CreativeTabScreenState.Access access,
	                           GuiGraphics graphics) {
		var state = access.ringInGoodFortune$creativeState();
		if (state.buttons().isEmpty()) return;
		var slots = screen.getMenu().slots;
		graphics.pose().pushPose();
		graphics.pose().translate(0, 0, 210);
		for (int index = 0; index < Math.min(45, slots.size()); index++) {
			var slot = slots.get(index);
			String marker = state.marker(slot.getItem());
			if (!marker.isEmpty()) FestivalWidgets.marker(graphics, slot.x + 9, slot.y + 9, marker.equals("+"));
		}
		graphics.pose().popPose();
	}

	public static int controlAt(CreativeModeInventoryScreen screen, CreativeTabScreenState state,
	                            double mouseX, double mouseY) {
		return CreativeSidebar.hitTest(screen.getGuiLeft(), screen.getGuiTop(), state.buttons().size(),
				state.sidebarWidth(), mouseX, mouseY);
	}
}
