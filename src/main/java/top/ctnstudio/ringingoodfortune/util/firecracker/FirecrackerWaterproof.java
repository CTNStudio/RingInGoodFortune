package top.ctnstudio.ringingoodfortune.util.firecracker;

import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.common.ItemAbilities;

import java.util.List;

public final class FirecrackerWaterproof {
	public static final BooleanProperty COATED = BooleanProperty.create("honeycomb_waterproof");
	public static final String COATED_TOOLTIP = "tooltip.ring_in_good_fortune.firecracker.honeycomb_waterproof";
	public static final String COATING_HINT = "tooltip.ring_in_good_fortune.firecracker.coating_hint";

	public static boolean isWaterproof(ItemStack stack) {
		return hasCoating(stack);
	}

	public static boolean canCoat(ItemStack stack) {
		return stack.is(ModItemTags.WAXABLE);
	}

	public static boolean hasCoating(ItemStack stack) {
		return canCoat(stack) && Boolean.TRUE.equals(stack.get(ModDataComponents.HONEYCOMB_WATERPROOF.get()));
	}

	public static ItemStack applyCoating(ItemStack stack) {
		if (!canCoat(stack)) {
			return stack;
		}
		ItemStack coated = stack.copyWithCount(1);
		coated.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
		return coated;
	}

	public static ItemStack removeCoating(ItemStack stack) {
		ItemStack uncoated = stack.copyWithCount(1);
		uncoated.remove(ModDataComponents.HONEYCOMB_WATERPROOF.get());
		return uncoated;
	}

	public static boolean isUnwaxTool(ItemStack stack) {
		return stack.is(ItemTags.AXES) || stack.canPerformAction(ItemAbilities.AXE_WAX_OFF);
	}

	public static List<Item> coatableItems() {
		return List.of(ModItems.FIRECRACKER.get(), ModItems.BIG_FIRECRACKERS.get(), ModItems.BIG_RED_CRACKER.get(),
				ModItems.TWO_STAGE_FIRECRACKER.get(), ModItems.EXPLOSIVE_BAMBOO.get(), ModItems.MATCH_CRACKER.get(),
				ModItems.FIRECRACKER_STRING.get(), ModItems.FESTIVAL_FIREWORK.get(), ModItems.BIG_FIREWORK.get());
	}

	public static List<Item> worldCoatableItems() {
		return coatableItems();
	}
}
