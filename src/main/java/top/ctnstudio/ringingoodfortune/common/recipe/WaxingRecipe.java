package top.ctnstudio.ringingoodfortune.common.recipe;

import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class WaxingRecipe extends CustomRecipe {

	@Override
	public boolean matches(CraftingInput input, @NotNull Level level) {
		boolean hasHoneycomb = false;
		boolean hasTarget = false;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(Items.HONEYCOMB)) {
				if (hasHoneycomb) {
					return false;
				}
				hasHoneycomb = true;
			} else if (stack.is(ModItemTags.WAXABLE_ITEMS) && !FirecrackerWaterproof.hasCoating(stack)) {
				if (hasTarget) {
					return false;
				}
				hasTarget = true;
			} else {
				return false;
			}
		}
		return hasHoneycomb && hasTarget;
	}

	@Override
	public @NotNull ItemStack assemble(CraftingInput input) {
		boolean hasHoneycomb = false;
		ItemStack target = ItemStack.EMPTY;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(Items.HONEYCOMB)) {
				if (hasHoneycomb) {
					return ItemStack.EMPTY;
				}
				hasHoneycomb = true;
			} else if (stack.is(ModItemTags.WAXABLE_ITEMS) && !FirecrackerWaterproof.hasCoating(stack)) {
				if (!target.isEmpty()) {
					return ItemStack.EMPTY;
				}
				target = stack;
			} else {
				return ItemStack.EMPTY;
			}
		}
		if (!hasHoneycomb || target.isEmpty()) {
			return ItemStack.EMPTY;
		}
		return FirecrackerWaterproof.applyCoating(target);
	}

	@Override
	public @NotNull RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return ModRecipeSerializers.WAXING.get();
	}
}
