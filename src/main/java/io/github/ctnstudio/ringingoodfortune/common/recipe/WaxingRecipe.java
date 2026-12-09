package io.github.ctnstudio.ringingoodfortune.common.recipe;

import io.github.ctnstudio.ringingoodfortune.registry.ModRecipeSerializers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItemTags;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class WaxingRecipe extends CustomRecipe {
    public WaxingRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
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
            } else if (stack.is(ModItemTags.WAXABLE) && !FirecrackerWaterproof.hasCoating(stack)) {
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
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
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
            } else if (stack.is(ModItemTags.WAXABLE) && !FirecrackerWaterproof.hasCoating(stack)) {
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
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.WAXING.get();
    }
}
