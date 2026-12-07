package io.github.ctnstudio.ringingoodfortune.client.creative;

import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class CreativeTabView {
    private static final int COLUMNS = 9;
    private static final int VISIBLE_ROWS = 5;

    private final List<ItemStack> slots;
    private final Map<Integer, Banner> banners;
    private final @Nullable ResourceLocation selectedCategory;

    private CreativeTabView(List<ItemStack> slots, Map<Integer, Banner> banners,
                            @Nullable ResourceLocation selectedCategory) {
        this.slots = List.copyOf(slots);
        this.banners = Map.copyOf(banners);
        this.selectedCategory = selectedCategory;
    }

    public static CreativeTabView build(CreativeTabLayout layout, Collection<ItemStack> source,
                                        @Nullable ResourceLocation category, Set<ResourceLocation> collapsed) {
        List<ItemStack> all = new ArrayList<>();
        List<ItemStack> selected = new ArrayList<>();
        var selectedRule = layout.categories().stream()
                .filter(candidate -> candidate.id().equals(category))
                .findFirst().orElse(null);
        for (ItemStack stack : source) {
            if (stack.isEmpty()) {
                continue;
            }
            all.add(stack);
            if (selectedRule != null && selectedRule.matches(stack)) {
                selected.add(stack);
            }
        }

        Map<CreativeTabLayout.Group, List<ItemStack>> sections = new LinkedHashMap<>();
        for (CreativeTabLayout.Group group : layout.groups()) {
            sections.put(group, new ArrayList<>());
        }
        List<ItemStack> ungrouped = new ArrayList<>();
        for (ItemStack stack : selected.isEmpty() ? all : selected) {
            List<ItemStack> destination = ungrouped;
            for (var section : sections.entrySet()) {
                if (section.getKey().matches(stack)) {
                    destination = section.getValue();
                    break;
                }
            }
            destination.add(stack);
        }

        List<ItemStack> slots = new ArrayList<>();
        Map<Integer, Banner> banners = new HashMap<>();
        for (var section : sections.entrySet()) {
            var group = section.getKey();
            if (!section.getValue().isEmpty()) {
                appendSection(slots, banners, section.getValue(),
                        new Banner(group.id(), group.title(), group.sprite(), collapsed.contains(group.id())));
            }
        }
        if (!ungrouped.isEmpty()) {
            var id = CreativeTabLayout.UNGROUPED;
            appendSection(slots, banners, ungrouped,
                    new Banner(id, Component.translatable("creative.ring_in_good_fortune.other"),
                            null, collapsed.contains(id)));
        }
        padTo(slots, VISIBLE_ROWS * COLUMNS);
        return new CreativeTabView(slots, banners, selected.isEmpty() ? null : category);
    }

    public List<ItemStack> slots() {
        return slots;
    }

    public @Nullable ResourceLocation selectedCategory() {
        return selectedCategory;
    }

    public @Nullable Banner banner(int row) {
        return banners.get(row);
    }

    public boolean isPadding(int slot) {
        return slot < 0 || slot >= slots.size() || slots.get(slot) == ItemStack.EMPTY;
    }

    public int maxFirstRow() {
        return slots.size() / COLUMNS - VISIBLE_ROWS;
    }

    public int rowOf(ResourceLocation groupId) {
        for (var entry : banners.entrySet()) {
            if (entry.getValue().id().equals(groupId)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    private static void appendSection(List<ItemStack> slots, Map<Integer, Banner> banners,
                                      List<ItemStack> items, Banner banner) {
        banners.put(slots.size() / COLUMNS, banner);
        padTo(slots, slots.size() + COLUMNS);
        if (!banner.collapsed()) {
            slots.addAll(items);
            padTo(slots, ((slots.size() + COLUMNS - 1) / COLUMNS) * COLUMNS);
        }
    }

    private static void padTo(List<ItemStack> slots, int size) {
        while (slots.size() < size) {
            slots.add(ItemStack.EMPTY);
        }
    }

    public static final class Banner {
        private final ResourceLocation id;
        private final Component title;
        private final @Nullable ResourceLocation sprite;
        private final boolean collapsed;

        private Banner(ResourceLocation id, Component title, @Nullable ResourceLocation sprite, boolean collapsed) {
            this.id = id;
            this.title = title.copy();
            this.sprite = sprite;
            this.collapsed = collapsed;
        }

        public ResourceLocation id() {
            return id;
        }

        public Component title() {
            return title.copy();
        }

        public @Nullable ResourceLocation sprite() {
            return sprite;
        }

        public boolean collapsed() {
            return collapsed;
        }
    }
}
