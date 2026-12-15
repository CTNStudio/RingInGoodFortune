package top.ctnstudio.ringingoodfortune.common.recipe;

import net.neoforged.neoforge.common.Tags;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerAdhesion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class StickyFirecrackerRecipe extends CustomRecipe {

	@Override
	public boolean matches(CraftingInput input, @NotNull Level level) {
		return !target(input).isEmpty();
	}

	@Override
	public @NotNull ItemStack assemble(CraftingInput input) {
		return FirecrackerAdhesion.apply(target(input));
	}

	private static ItemStack target(CraftingInput input) {
		ItemStack target = ItemStack.EMPTY;
		boolean hasSlime = false;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) continue;
			if (!hasSlime && stack.is(Tags.Items.SLIME_BALLS)) {
				hasSlime = true;
			} else if (target.isEmpty() && stack.is(ModItemTags.STICKY_TARGETS) && !FirecrackerAdhesion.isSticky(stack)) {
				target = stack;
			} else {
				return ItemStack.EMPTY;
			}
		}
		return hasSlime ? target : ItemStack.EMPTY;
	}

	@Override
	public @NotNull RecipeSerializer<? extends CustomRecipe> getSerializer() {
		return ModRecipeSerializers.STICKY_FIRECRACKER.get();
	}
}
