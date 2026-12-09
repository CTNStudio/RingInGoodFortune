package io.github.ctnstudio.ringingoodfortune.client.compat.jei;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class WorldWaxingRecipe {
    private final List<ItemStack> targets;
    private final Ingredient tool;
    private final List<ItemStack> resultItems;
    private final String hintKey;

    public WorldWaxingRecipe(List<ItemStack> targets, Ingredient tool, List<ItemStack> resultItems, String hintKey) {
        this.targets = List.copyOf(targets);
        this.tool = tool;
        this.resultItems = List.copyOf(resultItems);
        this.hintKey = hintKey;
    }

    public List<ItemStack> targets() {
        return targets;
    }

    public List<ItemStack> resultItems() {
        return resultItems;
    }

    public Ingredient tool() {
        return tool;
    }

    public String hintKey() {
        return hintKey;
    }
}
