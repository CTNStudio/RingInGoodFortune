package top.ctnstudio.ringingoodfortune.common.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

public final class UnwaxingRecipe extends CustomRecipe {
	public UnwaxingRecipe(ResourceLocation id, CraftingBookCategory category) {
		super(id, category);
	}

	private static ItemStack findTarget(CraftingContainer input) {
		if (input.getItems().stream().filter(stack -> !stack.isEmpty()).count() != 2) {
			return ItemStack.EMPTY;
		}
		ItemStack target = ItemStack.EMPTY;
		boolean hasTool = false;
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.is(ModItemTags.UNWAXABLE_ITEMS) && FirecrackerWaterproof.hasCoating(stack)) {
				target = stack;
			} else if (FirecrackerWaterproof.isUnwaxTool(stack)) {
				hasTool = true;
			}
		}
		return hasTool ? target : ItemStack.EMPTY;
	}

	@Override
	public boolean matches(@NotNull CraftingContainer input, @NotNull Level level) {
		return !findTarget(input).isEmpty();
	}

	@Override
	public @NotNull ItemStack assemble(@NotNull CraftingContainer input, @NotNull RegistryAccess registries) {
		ItemStack target = findTarget(input);
		return target.isEmpty() ? ItemStack.EMPTY : FirecrackerWaterproof.removeCoating(target);
	}

	@Override
	public @NotNull NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (!(stack.is(ModItemTags.UNWAXABLE_ITEMS) && FirecrackerWaterproof.hasCoating(stack))
					&& FirecrackerWaterproof.isUnwaxTool(stack)) {
				ItemStack tool = stack.copyWithCount(1);
				if (!tool.isDamageableItem()) {
					remaining.set(slot, tool);
				} else if (tool.getDamageValue() + 1 < tool.getMaxDamage()) {
					tool.setDamageValue(tool.getDamageValue() + 1);
					remaining.set(slot, tool);
				}
			}
		}
		return remaining;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public @NotNull RecipeSerializer<?> getSerializer() {
		return ModRecipeSerializers.UNWAXING.get();
	}
}
