package io.github.ctnstudio.ringingoodfortune.client.compat.jei;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

public final class DynamicTagCraftingRecipe extends ShapelessRecipe {
	private final Mode mode;
	private final List<Ingredient> materials;
	private final TagKey<Item> targetTag;

	public DynamicTagCraftingRecipe(Mode mode, TagKey<Item> targetTag, List<Ingredient> ingredients) {
		super(new Recipe.CommonInfo(false), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
				new ItemStackTemplate(ingredients.getFirst().items().findFirst().orElseThrow()), ingredients);
		this.materials = List.copyOf(ingredients);
		this.mode = mode;
		this.targetTag = targetTag;
	}

	public List<Ingredient> materials() {
		return materials;
	}

	public Mode mode() {
		return mode;
	}

	public TagKey<Item> targetTag() {
		return targetTag;
	}

	public enum Mode {
		WAX,
		UNWAX,
		FIREWORK_REPLACE,
		FIREWORK_MULTI,
		FIREWORK_UNLOAD
	}
}
