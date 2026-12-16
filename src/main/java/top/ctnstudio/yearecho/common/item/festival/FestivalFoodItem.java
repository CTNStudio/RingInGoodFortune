package top.ctnstudio.yearecho.common.item.festival;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class FestivalFoodItem extends Item {
	private final @Nullable Item container;

	public FestivalFoodItem(@Nullable Item container, Properties properties) {
		super(properties);
		this.container = container;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		ItemStack remaining = super.finishUsingItem(stack, level, user);
		if (container == null) return remaining;
		if (user instanceof Player player && player.getAbilities().instabuild) return remaining;
		ItemStack empty = new ItemStack(container);
		if (remaining.isEmpty()) return empty;
		if (!level.isClientSide && (!(user instanceof Player player) || !player.addItem(empty))) user.spawnAtLocation(empty);
		return remaining;
	}
}
