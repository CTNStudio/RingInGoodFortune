package io.github.ctnstudio.ringingoodfortune.client.creative;

import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.util.client.creative.CreativeTabBannerUtil;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class CreativeTabScreenState {
    private final Map<CreativeModeTab, TabSelection> selections = new IdentityHashMap<>();
    private final Map<Integer, Control> pressedControls = new LinkedHashMap<>();
    private @Nullable TabSelection selection;
    private @Nullable CreativeTabLayout layout;
    private @Nullable CreativeTabView view;
    private List<ItemStack> source = List.of();

    public void activate(CreativeModeTab tab, CreativeTabLayout layout, Collection<ItemStack> items) {
        this.layout = layout;
        this.source = List.copyOf(items);
        TabSelection active = selections.computeIfAbsent(tab, ignored -> new TabSelection(layout.groups()));
        this.selection = active;
        rebuild(layout, active);
    }

    public void deactivate() {
        layout = null;
        selection = null;
        view = null;
        source = List.of();
    }

    public @Nullable CreativeTabView view() {
        return view;
    }

    public int firstRow(float scroll) {
        return view == null ? 0 : CreativeTabBannerUtil.firstRow(scroll, view.maxFirstRow());
    }

    public boolean isPadding(int firstRow, int visibleSlot) {
        int index = CreativeTabBannerUtil.logicalSlot(firstRow, visibleSlot);
        return view != null && index < view.slots().size() && view.isPadding(index);
    }

    public boolean refreshAfterTagUpdate() {
        if (layout == null || selection == null || view == null) {
            return false;
        }

        rebuild(layout, selection);
        return true;
    }

    public @Nullable Component categoryTitle() {
        if (layout == null || selection == null || layout.categories().isEmpty()) {
            return null;
        }

        for (var category : layout.categories()) {
            if (category.id().equals(selection.category)) {
                return category.title();
            }
        }

        return Component.translatable(CreativeTabLayout.ALL_TITLE_KEY);
    }

    public void press(int button, boolean actionable, @Nullable ResourceLocation group) {
        if (selection != null) {
            pressedControls.put(button, new Control(selection, actionable, group));
        }
    }

    public boolean isPressed(int button) {
        return pressedControls.containsKey(button);
    }

    public boolean release(int button, boolean overControl, @Nullable ResourceLocation group) {
        Control control = pressedControls.remove(button);
        return control != null && control.actionable && control.selection == selection && overControl
                && Objects.equals(control.group, group);
    }

    public void cycleCategory() {
        if (layout == null || selection == null) {
            return;
        }

        boolean tryNext = selection.category == null;
        for (var category : layout.categories()) {
            if (tryNext) {
                selection.category = category.id();
                if (rebuild(layout, selection).selectedCategory() != null) {
                    return;
                }
            } else {
                tryNext = category.id().equals(selection.category);
            }
        }

        selection.category = null;
        rebuild(layout, selection);
    }

    public int toggle(ResourceLocation group, int firstRow) {
        if (layout == null || selection == null || view == null) {
            return firstRow;
        }

        int oldRow = view.rowOf(group);
        if (oldRow < 0) {
            return firstRow;
        }

        if (!selection.collapsed.add(group)) {
            selection.collapsed.remove(group);
        }
        int newRow = rebuild(layout, selection).rowOf(group);
        return newRow < 0 ? firstRow : newRow - (oldRow - firstRow);
    }

    private CreativeTabView rebuild(CreativeTabLayout layout, TabSelection selection) {
        CreativeTabView rebuilt = CreativeTabView.build(layout, source, selection.category, selection.collapsed);
        selection.category = rebuilt.selectedCategory();
        view = rebuilt;
        return rebuilt;
    }

    private static final class TabSelection {
        private @Nullable ResourceLocation category;
        private final Set<ResourceLocation> collapsed = new LinkedHashSet<>();

        private TabSelection(List<CreativeTabLayout.Group> groups) {
            for (var group : groups) {
                if (!group.defaultExpanded()) {
                    collapsed.add(group.id());
                }
            }
        }
    }

    private static final class Control {
        private final TabSelection selection;
        private final boolean actionable;
        private final @Nullable ResourceLocation group;

        private Control(TabSelection selection, boolean actionable, @Nullable ResourceLocation group) {
            this.selection = selection;
            this.actionable = actionable;
            this.group = group;
        }
    }

    public interface Access {
        CreativeTabScreenState ringInGoodFortune$creativeState();

        int ringInGoodFortune$firstRow();

        int ringInGoodFortune$searchLeft();

        void ringInGoodFortune$showLayout(int firstRow);
    }
}
