package top.ctnstudio.ringingoodfortune.util.firecracker;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.common.ItemAbilities;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;
import top.ctnstudio.ringingoodfortune.registry.RGFItemTags;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

import java.util.List;

public final class FirecrackerWaterproof {
	public static final BooleanProperty COATED = BooleanProperty.create("honeycomb_waterproof");
	public static final String COATED_TOOLTIP = "tooltip.ring_in_good_fortune.firecracker.honeycomb_waterproof";
	public static final String COATING_HINT = "tooltip.ring_in_good_fortune.firecracker.coating_hint";

	public static boolean isWaterproof(ItemStack stack) {
		return hasCoating(stack);
	}

	public static boolean canCoat(ItemStack stack) {
		return stack.is(RGFItemTags.WAXABLE);
	}

	public static boolean hasCoating(ItemStack stack) {
		return canCoat(stack) && Boolean.TRUE.equals(stack.get(RGFDataComponents.HONEYCOMB_WATERPROOF.get()));
	}

	public static ItemStack applyCoating(ItemStack stack) {
		if (!canCoat(stack)) {
			return stack;
		}
		ItemStack coated = stack.copyWithCount(1);
		coated.set(RGFDataComponents.HONEYCOMB_WATERPROOF.get(), true);
		return coated;
	}

	public static ItemStack removeCoating(ItemStack stack) {
		ItemStack uncoated = stack.copyWithCount(1);
		uncoated.remove(RGFDataComponents.HONEYCOMB_WATERPROOF.get());
		return uncoated;
	}

	public static boolean isUnwaxTool(ItemStack stack) {
		return stack.is(ItemTags.AXES) || stack.canPerformAction(ItemAbilities.AXE_WAX_OFF);
	}

	public static List<Item> coatableItems() {
		return List.of(RGFItems.FIRECRACKER.get(), RGFItems.BIG_FIRECRACKERS.get(), RGFItems.BIG_RED_CRACKER.get(),
				RGFItems.TWO_STAGE_FIRECRACKER.get(), RGFItems.EXPLOSIVE_BAMBOO.get(), RGFItems.MATCH_CRACKER.get(),
				RGFItems.FIRECRACKER_STRING.get(), RGFItems.FESTIVAL_FIREWORK.get(), RGFItems.BIG_FIREWORK.get());
	}

	public static List<Item> worldCoatableItems() {
		return coatableItems();
	}
}
