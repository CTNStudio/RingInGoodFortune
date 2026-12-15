package top.ctnstudio.ringingoodfortune.client.creative;

import net.minecraft.core.component.DataComponents;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import top.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CreativeTabView {
	static List<ItemStack> build(CreativeTabLayout layout, List<ItemStack> source, int selectedFilter,
	                             Predicate<CreativeTabLayout.Group> expanded, Map<ItemStack, CreativeTabLayout.Group> headers,
	                           Map<ItemStack, CreativeTabLayout.Group> membersByStack) {
		headers.clear();
		membersByStack.clear();
		var filter = selectedFilter < 0 ? null : layout.filters().get(selectedFilter);
		List<ItemStack> items = source.stream().filter(stack -> !stack.isEmpty() && (filter == null || filter.matches(stack))).toList();
		List<ItemStack> visible = new ArrayList<>();
		append(layout, null, items, expanded, headers, membersByStack, visible);
		return visible;
	}

	private static void append(CreativeTabLayout layout, CreativeTabLayout.Group parent, List<ItemStack> items,
	                           Predicate<CreativeTabLayout.Group> expanded, Map<ItemStack, CreativeTabLayout.Group> headers,
	                           Map<ItemStack, CreativeTabLayout.Group> membersByStack,
	                           List<ItemStack> visible) {
		List<ItemStack> remaining = new ArrayList<>(items);
		for (var group : layout.groups()) {
			if (parent == null ? group.parent() != null : !parent.id().equals(group.parent())) continue;
			List<ItemStack> members = remaining.stream().filter(group::matches).toList();
			if (members.isEmpty()) continue;
			boolean open = expanded.test(group);
			var header = members.get(0).copyWithCount(1);
			var name = Component.literal(open ? "− " : "+ ").append(group.title()).append("  (" + members.size() + ")");
			header.set(DataComponents.CUSTOM_NAME, name);
			headers.put(header, group);
		membersByStack.put(header, group);
			visible.add(header);
			if (open) append(layout, group, members, expanded, headers, membersByStack, visible);
			remaining.removeAll(members);
		}
		if (parent != null) remaining.forEach(stack -> membersByStack.put(stack, parent));
		visible.addAll(remaining);
	}
}
