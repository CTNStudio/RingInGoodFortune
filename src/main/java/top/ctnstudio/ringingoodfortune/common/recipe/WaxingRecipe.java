package top.ctnstudio.ringingoodfortune.common.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

public final class WaxingRecipe extends CustomRecipe {
	public WaxingRecipe(ResourceLocation id, CraftingBookCategory category) {
		super(id, category);
	}

	@Override
	public boolean matches(CraftingContainer input, @NotNull Level level) {
		boolean hasHoneycomb = false;
		boolean hasTarget = false;
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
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
	public @NotNull ItemStack assemble(CraftingContainer input, @NotNull RegistryAccess registries) {
		boolean hasHoneycomb = false;
		ItemStack target = ItemStack.EMPTY;
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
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
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public @NotNull RecipeSerializer<?> getSerializer() {
		return ModRecipeSerializers.WAXING.get();
	}
}
