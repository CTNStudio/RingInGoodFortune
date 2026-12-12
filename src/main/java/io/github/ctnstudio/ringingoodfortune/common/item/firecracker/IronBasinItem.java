package io.github.ctnstudio.ringingoodfortune.common.item.firecracker;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IronBasinItem extends Item {
	public IronBasinItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	@Nullable
	public EquipmentSlot getEquipmentSlot(@NotNull ItemStack stack) {
		return EquipmentSlot.HEAD;
	}
}
