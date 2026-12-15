package top.ctnstudio.ringingoodfortune.util.firecracker;

import net.minecraft.world.item.ItemStack;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;

public final class FirecrackerAdhesion {
	public static final String NAME = "item.ring_in_good_fortune.sticky_firecracker";

	private FirecrackerAdhesion() {}

	public static boolean isSticky(ItemStack stack) {
		return Boolean.TRUE.equals(stack.get(RGFDataComponents.STICKY.get()));
	}

	public static ItemStack apply(ItemStack stack) {
		if (stack.isEmpty()) return ItemStack.EMPTY;
		ItemStack result = stack.copyWithCount(1);
		result.set(RGFDataComponents.STICKY.get(), true);
		return result;
	}
}
