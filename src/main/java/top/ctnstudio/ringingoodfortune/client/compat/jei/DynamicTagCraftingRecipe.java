package top.ctnstudio.ringingoodfortune.client.compat.jei;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;

import java.util.List;

public final class DynamicTagCraftingRecipe extends ShapelessRecipe {
	private final Mode mode;
	private final TagKey<Item> targetTag;
	private final List<Ingredient> recipeIngredients;

	public DynamicTagCraftingRecipe(Mode mode, TagKey<Item> targetTag, List<Ingredient> ingredients) {
		super(new Recipe.CommonInfo(false),
				new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
				new ItemStackTemplate(Items.BARRIER),
				List.of(ingredients.toArray(Ingredient[]::new)));
		this.mode = mode;
		this.targetTag = targetTag;
		this.recipeIngredients = List.copyOf(ingredients);
	}

	public Mode mode() {
		return mode;
	}

	public TagKey<Item> targetTag() {
		return targetTag;
	}

	public List<Ingredient> recipeIngredients() {
		return recipeIngredients;
	}

	public enum Mode {
		WAX,
		UNWAX,
		FIREWORK_REPLACE,
		FIREWORK_MULTI,
		FIREWORK_UNLOAD
	}
}
