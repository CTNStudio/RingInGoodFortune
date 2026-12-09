package io.github.ctnstudio.ringingoodfortune.client.creative;

import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.util.client.creative.CreativeTabBannerUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

public final class CreativeTabView {
    private static final int ITEMS_PER_PAGE = CreativeTabBannerUtil.VISIBLE_SLOTS;

    private final List<ItemStack> slots;
    private final int page;
    private final int pageCount;

    private CreativeTabView(List<ItemStack> slots, int page, int pageCount) {
        this.slots = List.copyOf(slots);
        this.page = page;
        this.pageCount = pageCount;
    }

    public static CreativeTabView build(CreativeTabLayout layout, Collection<ItemStack> source,
                                        int selectedFilter, int page) {
        Map<CreativeTabLayout.Group, List<ItemStack>> sections = new LinkedHashMap<>();
        for (CreativeTabLayout.Group group : layout.groups()) {
            sections.put(group, new ArrayList<>());
        }
        List<ItemStack> ungrouped = new ArrayList<>();
        for (ItemStack stack : source) {
            if (stack.isEmpty() || (selectedFilter >= 0 && !layout.filters().get(selectedFilter).matches(stack))) {
                continue;
            }
            List<ItemStack> destination = ungrouped;
            for (var section : sections.entrySet()) {
                if (section.getKey().matches(stack)) {
                    destination = section.getValue();
                    break;
                }
            }
            destination.add(stack);
        }

        List<ItemStack> visibleItems = new ArrayList<>();
        sections.values().forEach(visibleItems::addAll);
        visibleItems.addAll(ungrouped);
        int pageCount = Math.max(1, Math.ceilDiv(visibleItems.size(), ITEMS_PER_PAGE));
        int currentPage = Math.clamp(page, 0, pageCount - 1);
        int start = currentPage * ITEMS_PER_PAGE;
        List<ItemStack> slots = new ArrayList<>(ITEMS_PER_PAGE);
        slots.addAll(visibleItems.subList(start, Math.min(start + ITEMS_PER_PAGE, visibleItems.size())));
        while (slots.size() < ITEMS_PER_PAGE) {
            slots.add(ItemStack.EMPTY);
        }
        return new CreativeTabView(slots, currentPage, pageCount);
    }

    public List<ItemStack> slots() {
        return slots;
    }

    public boolean isPadding(int slot) {
        return slot < 0 || slot >= slots.size() || slots.get(slot).isEmpty();
    }

    public int page() {
        return page;
    }

    public int pageCount() {
        return pageCount;
    }
}
