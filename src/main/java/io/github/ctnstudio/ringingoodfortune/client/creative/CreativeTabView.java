package io.github.ctnstudio.ringingoodfortune.client.creative;

import net.minecraft.world.item.ItemStack;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CreativeTabView {
	static List<ItemStack> build(CreativeTabLayout layout, List<ItemStack> source, int selectedFilter) {
		if (selectedFilter < 0 && layout.groups().isEmpty()) {
			return source;
		}
		var filter = selectedFilter < 0 ? null : layout.filters().get(selectedFilter);
		Map<CreativeTabLayout.Group, List<ItemStack>> sections = new LinkedHashMap<>();
		for (CreativeTabLayout.Group group : layout.groups()) {
			sections.put(group, new ArrayList<>());
		}
		List<ItemStack> ungrouped = new ArrayList<>();
		for (ItemStack stack : source) {
			if (stack.isEmpty() || (filter != null && !filter.matches(stack))) {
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

		if (sections.isEmpty()) {
			return ungrouped;
		}
		List<ItemStack> visibleItems = new ArrayList<>(source.size());
		sections.values().forEach(visibleItems::addAll);
		visibleItems.addAll(ungrouped);
		return visibleItems;
	}
}
