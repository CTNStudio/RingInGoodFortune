package top.ctnstudio.ringingoodfortune.client.creative;

import net.minecraft.network.chat.Component;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;

import java.util.ArrayList;
import java.util.List;

final class CreativeSidebar {
	static final int WIDTH = 24;
	static final int LABEL_WIDTH = 54;
	static final int HEIGHT = 17;
	static final int FILTERS_PER_PAGE = 5;
	private static final int ROW_STEP = HEIGHT + 1;
	private static final int PANEL_HEIGHT = 136;
	private static final String FILTER_KEY = "creative.ring_in_good_fortune.filter.";

	enum Action { FILTER, FILTER_PAGE }

	static final class Button {
		final Action action;
		final int target;
		final Component label;
		final Component tooltip;
		final boolean selected;

		Button(Action action, int target, Component label, Component tooltip, boolean selected) {
			this.action = action;
			this.target = target;
			this.label = label;
			this.tooltip = tooltip;
			this.selected = selected;
		}
	}

	static List<Button> build(CreativeTabLayout layout, int filterPage, int selectedFilter) {
		var filters = layout.filters();
		List<Button> buttons = new ArrayList<>();
		if (!layout.usesToggleFilters()) {
			buttons.add(new Button(Action.FILTER, -1, Component.literal("*"),
					Component.translatable(CreativeTabLayout.ALL_TITLE_KEY), selectedFilter == -1));
		}
		int first = filterPage * FILTERS_PER_PAGE;
		int end = Math.min(first + FILTERS_PER_PAGE, filters.size());
		for (int index = first; index < end; index++) {
			var filter = filters.get(index);
			buttons.add(new Button(Action.FILTER, index, filter.label(), filter.title(), selectedFilter == index));
		}
		if (filterPage > 0) {
			buttons.add(new Button(Action.FILTER_PAGE, filterPage - 1, Component.literal("▲"),
					Component.translatable(FILTER_KEY + "previous_page"), false));
		}
		if (end < filters.size()) {
			buttons.add(new Button(Action.FILTER_PAGE, filterPage + 1, Component.literal("▼"),
					Component.translatable(FILTER_KEY + "next_page"), false));
		}
		return List.copyOf(buttons);
	}

	static int left(int guiLeft, int width) {
		return Math.max(0, guiLeft - width - 3);
	}

	static int top(int guiTop, int count, int row) {
		int offset = Math.min(18, (PANEL_HEIGHT - count * ROW_STEP + 1) / 2);
		return guiTop + offset + row * ROW_STEP;
	}

	static int hitTest(int guiLeft, int guiTop, int count, int width, double mouseX, double mouseY) {
		double horizontal = mouseX - left(guiLeft, width);
		double vertical = mouseY - top(guiTop, count, 0);
		if (horizontal < 0 || horizontal >= width || vertical < 0 || vertical >= count * ROW_STEP
				|| vertical % ROW_STEP >= HEIGHT) {
			return -1;
		}
		return (int) vertical / ROW_STEP;
	}
}
