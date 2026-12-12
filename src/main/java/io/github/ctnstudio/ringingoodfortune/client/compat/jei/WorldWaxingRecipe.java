package io.github.ctnstudio.ringingoodfortune.client.compat.jei;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public record WorldWaxingRecipe(
		List<ItemStack> targets,
		Ingredient tool,
		List<ItemStack> resultItems,
		String hintKey) {
	public WorldWaxingRecipe(List<ItemStack> targets, Ingredient tool, List<ItemStack> resultItems, String hintKey) {
		this.targets = List.copyOf(targets);
		this.tool = tool;
		this.resultItems = List.copyOf(resultItems);
		this.hintKey = hintKey;
	}
}
