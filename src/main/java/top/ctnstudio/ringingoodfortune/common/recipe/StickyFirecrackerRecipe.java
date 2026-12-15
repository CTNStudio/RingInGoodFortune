package top.ctnstudio.ringingoodfortune.common.recipe;

import top.ctnstudio.ringingoodfortune.registry.ModCommonItemTags;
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
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerAdhesion;

public final class StickyFirecrackerRecipe extends CustomRecipe {
	public StickyFirecrackerRecipe(ResourceLocation id, CraftingBookCategory category) {
		super(id, category);
	}

	@Override
	public boolean matches(CraftingContainer input, @NotNull Level level) {
		return !target(input).isEmpty();
	}

	@Override
	public @NotNull ItemStack assemble(CraftingContainer input, @NotNull RegistryAccess registries) {
		return FirecrackerAdhesion.apply(target(input));
	}

	private static ItemStack target(CraftingContainer input) {
		ItemStack target = ItemStack.EMPTY;
		boolean hasSlime = false;
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) continue;
			if (!hasSlime && stack.is(ModCommonItemTags.SLIME_BALLS)) {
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
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public @NotNull RecipeSerializer<?> getSerializer() {
		return ModRecipeSerializers.STICKY_FIRECRACKER.get();
	}
}
