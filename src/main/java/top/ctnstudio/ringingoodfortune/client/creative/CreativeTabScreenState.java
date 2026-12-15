package top.ctnstudio.ringingoodfortune.client.creative;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;

import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class CreativeTabScreenState {
	private final Map<ItemStack, CreativeTabLayout.Group> members = new IdentityHashMap<>();
	private final Map<ItemStack, CreativeTabLayout.Group> headers = new IdentityHashMap<>();
	private final Map<CreativeModeTab, TabSelection> selections = new IdentityHashMap<>();
	private List<CreativeSidebar.Button> buttons = List.of();
	private int pressedControl = -1;
	private @Nullable TabSelection selection;
	private @Nullable CreativeTabLayout layout;
	private List<ItemStack> source = List.of();

	public void activate(CreativeModeTab tab, CreativeTabLayout layout, Collection<ItemStack> items) {
		this.layout = layout;
		this.source = List.copyOf(items);
		TabSelection active = selections.computeIfAbsent(tab, ignored -> new TabSelection());
		active.selectedFilter = Math.min(active.selectedFilter, layout.filters().size() - 1);
		int lastPage = Math.max(0, layout.filters().size() - 1) / CreativeSidebar.FILTERS_PER_PAGE;
		active.filterPage = Math.min(active.filterPage, lastPage);
		this.selection = active;
		refreshButtons(layout, active);
	}

	public void deactivate() {
		headers.clear();
		members.clear();
		layout = null;
		selection = null;
		buttons = List.of();
		source = List.of();
		pressedControl = -1;
	}

	public boolean isActive() {
		return layout != null;
	}

	public List<ItemStack> visibleItems() {
		return layout == null || selection == null ? List.of()
				: CreativeTabView.build(layout, source, selection.selectedFilter, this::expanded, headers, members);
	}

	private boolean expanded(CreativeTabLayout.Group group) {
		return selection.expansion.getOrDefault(group, group.defaultExpanded());
	}

	boolean connected(ItemStack first, ItemStack second) {
		var group = members.get(first);
		return group != null && group == members.get(second);
	}

	public String marker(ItemStack stack) {
		var group = headers.get(stack);
		return group == null ? "" : expanded(group) ? "−" : "+";
	}

	public boolean toggle(ItemStack stack) {
		var group = headers.get(stack);
		if (group == null || selection == null) return false;
		selection.expansion.put(group, !expanded(group));
		return true;
	}

	public void press(int control) {
		pressedControl = control;
	}

	public boolean isPressed() {
		return pressedControl >= 0;
	}

	public boolean release(int control) {
		boolean matches = control >= 0 && pressedControl == control;
		pressedControl = -1;
		return matches;
	}

	int sidebarWidth() {
		return layout != null && layout.usesToggleFilters() ? CreativeSidebar.LABEL_WIDTH : CreativeSidebar.WIDTH;
	}

	List<CreativeSidebar.Button> buttons() {
		return buttons;
	}

	public boolean activateControl(int index) {
		if (layout == null || selection == null || index < 0 || index >= buttons.size()) {
			return false;
		}
		var button = buttons.get(index);
		if (button.selected && !layout.usesToggleFilters()) {
			return false;
		}
		if (button.action == CreativeSidebar.Action.FILTER_PAGE) {
			selection.filterPage = button.target;
		} else {
			selection.selectedFilter = button.selected ? -1 : button.target;
		}
		refreshButtons(layout, selection);
		return button.action == CreativeSidebar.Action.FILTER;
	}

	private void refreshButtons(CreativeTabLayout layout, TabSelection selection) {
		pressedControl = -1;
		buttons = CreativeSidebar.build(layout, selection.filterPage, selection.selectedFilter);
	}

	public interface Access {
		CreativeTabScreenState ringInGoodFortune$creativeState();

		void ringInGoodFortune$showLayout(boolean resetScroll);
	}

	private static final class TabSelection {
		private final Map<CreativeTabLayout.Group, Boolean> expansion = new IdentityHashMap<>();
		private int selectedFilter = -1;
		private int filterPage;
	}
}
