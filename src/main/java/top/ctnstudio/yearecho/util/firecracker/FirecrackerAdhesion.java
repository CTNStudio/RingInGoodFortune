package top.ctnstudio.yearecho.util.firecracker;

import net.minecraft.world.item.ItemStack;
import top.ctnstudio.yearecho.registry.ModDataComponents;

public final class FirecrackerAdhesion {
	public static final String NAME = "item.yearecho.sticky_firecracker";

	private FirecrackerAdhesion() {}

	public static boolean isSticky(ItemStack stack) {
		return Boolean.TRUE.equals(stack.get(ModDataComponents.STICKY.get()));
	}

	public static ItemStack apply(ItemStack stack) {
		if (stack.isEmpty()) return ItemStack.EMPTY;
		ItemStack result = stack.copyWithCount(1);
		result.set(ModDataComponents.STICKY.get(), true);
		return result;
	}
}
