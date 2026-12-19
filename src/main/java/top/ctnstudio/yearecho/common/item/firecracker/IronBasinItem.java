package top.ctnstudio.yearecho.common.item.firecracker;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainTool;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IronBasinItem extends GrainTool {
	public IronBasinItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	@Nullable
	public EquipmentSlot getEquipmentSlot(@NotNull ItemStack stack) {
		return EquipmentSlot.HEAD;
	}
}
