package io.github.ctnstudio.ringingoodfortune.client.compat.jei;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class WorldWaxingRecipe {
    private final ItemStack target;
    private final Ingredient tool;
    private final ItemStack result;
    private final String hintKey;

    public WorldWaxingRecipe(ItemStack target, Ingredient tool, ItemStack result, String hintKey) {
        this.target = target;
        this.tool = tool;
        this.result = result;
        this.hintKey = hintKey;
    }

    public ItemStack target() {
        return target;
    }

    public Ingredient tool() {
        return tool;
    }

    public ItemStack result() {
        return result;
    }

    public String hintKey() {
        return hintKey;
    }
}
