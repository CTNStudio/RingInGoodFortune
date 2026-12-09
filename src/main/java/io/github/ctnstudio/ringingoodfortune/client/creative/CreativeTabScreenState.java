package io.github.ctnstudio.ringingoodfortune.client.creative;

import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class CreativeTabScreenState {
    public static final int FILTERS_PER_PAGE = 5;
    private final Map<CreativeModeTab, TabSelection> selections = new IdentityHashMap<>();
    private int pressedControl = -1;
    private @Nullable TabSelection selection;
    private @Nullable CreativeTabLayout layout;
    private @Nullable CreativeTabView view;
    private List<ItemStack> source = List.of();

    public void activate(CreativeModeTab tab, CreativeTabLayout layout, Collection<ItemStack> items) {
        this.layout = layout;
        this.source = List.copyOf(items);
        TabSelection active = selections.computeIfAbsent(tab, ignored -> new TabSelection());
        active.selectedFilter = Math.min(active.selectedFilter, layout.filters().size() - 1);
        active.filterPage = Math.clamp(active.filterPage, 0, filterPageCount() - 1);
        this.selection = active;
        rebuild(layout, active);
    }

    public void deactivate() {
        layout = null;
        selection = null;
        view = null;
        source = List.of();
        pressedControl = -1;
    }

    public @Nullable CreativeTabView view() {
        return view;
    }

    public boolean refreshAfterTagUpdate() {
        if (layout == null || selection == null || view == null) {
            return false;
        }

        rebuild(layout, selection);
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

    public void selectFilter(int filter) {
        if (layout == null || selection == null) {
            return;
        }
        selection.selectedFilter = filter;
        selection.itemPage = 0;
        rebuild(layout, selection);
    }

    public void changeFilterPage(int amount) {
        if (selection == null) {
            return;
        }
        selection.filterPage = Math.clamp(selection.filterPage + amount, 0, filterPageCount() - 1);
    }

    public void changeItemPage(int amount) {
        if (layout == null || selection == null || view == null) {
            return;
        }
        selection.itemPage = Math.clamp(selection.itemPage + amount, 0, view.pageCount() - 1);
        rebuild(layout, selection);
    }

    public int filterPage() {
        return selection == null ? 0 : selection.filterPage;
    }

    public int selectedFilter() {
        return selection == null ? -1 : selection.selectedFilter;
    }

    public int itemPage() {
        return selection == null ? 0 : selection.itemPage;
    }

    public int itemPageCount() {
        return view == null ? 1 : view.pageCount();
    }

    public int filterPageCount() {
        return layout == null ? 1 : Math.max(1, Math.ceilDiv(layout.filters().size(), FILTERS_PER_PAGE));
    }

    public List<CreativeTabLayout.Filter> visibleFilters() {
        if (layout == null) {
            return List.of();
        }
        int start = filterPage() * FILTERS_PER_PAGE;
        return layout.filters().subList(start, Math.min(start + FILTERS_PER_PAGE, layout.filters().size()));
    }

    public boolean sidebarButtonVisible(int index) {
        if (layout == null || index < 0) {
            return false;
        }
        if (index == 0) {
            return true;
        }
        if (index <= visibleFilters().size()) {
            return true;
        }
        return index == 6 && selection != null && selection.filterPage > 0
                || index == 7 && selection != null && selection.filterPage + 1 < filterPageCount();
    }

    public boolean isActive() {
        return layout != null && view != null;
    }

    private void rebuild(CreativeTabLayout layout, TabSelection selection) {
        view = CreativeTabView.build(layout, source, selection.selectedFilter, selection.itemPage);
        selection.itemPage = view.page();
    }

    private static final class TabSelection {
        private int selectedFilter = -1;
        private int filterPage;
        private int itemPage;
    }

    public interface Access {
        CreativeTabScreenState ringInGoodFortune$creativeState();

        void ringInGoodFortune$showLayout();
    }
}
