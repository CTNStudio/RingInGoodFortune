package top.ctnstudio.ringingoodfortune.api.tick;

import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

@FunctionalInterface
public interface StackTicker {
	boolean tick(ItemStack current, Consumer<ItemStack> replace);

	default boolean tickSlot(Container inventory, int slot) {
		return tick(inventory.getItem(slot), replacement -> {
			inventory.setItem(slot, replacement);
			inventory.setChanged();
		});
	}

	default boolean tickCarried(AbstractContainerMenu menu) {
		return tick(menu.getCarried(), menu::setCarried);
	}

	default boolean tickDrop(ItemEntity drop) {
		return !drop.isRemoved() && tick(drop.getItem(), replacement -> {
			if (replacement.isEmpty()) {
				drop.discard();
			} else {
				drop.setItem(replacement);
			}
		});
	}
}
