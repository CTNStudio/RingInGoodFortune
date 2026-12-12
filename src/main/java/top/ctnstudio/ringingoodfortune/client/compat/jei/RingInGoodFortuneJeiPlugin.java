package top.ctnstudio.ringingoodfortune.client.compat.jei;

import it.unimi.dsi.fastutil.ints.IntList;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.registration.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.gameplay.firework.Fireworks;
import top.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import top.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@JeiPlugin
public final class RingInGoodFortuneJeiPlugin implements IModPlugin {
	private static final RegistryAccess EMPTY_LOOKUP = RegistryAccess.EMPTY;

	private static void addDynamicRecipe(
			List<CraftingRecipe> recipes,
			String path,
			DynamicTagCraftingRecipe.Mode mode,
			TagKey<Item> targetTag,
			Ingredient... ingredients) {
		if (taggedItems(targetTag).findAny().isEmpty()
				|| Arrays.stream(ingredients).skip(1).anyMatch(ingredient -> stacks(ingredient).isEmpty())) {
			return;
		}
		ResourceLocation id = RingInGoodFortune.identifier(path);
		recipes.add(new DynamicTagCraftingRecipe(id, mode, targetTag, List.of(ingredients)));
	}

	private static List<ItemStack> stacks(Ingredient ingredient) {
		return Arrays.stream(ingredient.getItems()).filter(stack -> !stack.isEmpty()
				&& !stack.is(Items.BARRIER)).map(ItemStack::copy).toList();
	}

	private static List<Item> coatingItems() {
		return Stream.concat(taggedItems(ModItemTags.WAXABLE), taggedItems(ModItemTags.UNWAXABLE)).distinct().toList();
	}

	private static ItemStack displayTarget(DynamicTagCraftingRecipe.Mode mode, ItemStack source) {
		ItemStack stack = source.copy();
		if (mode == DynamicTagCraftingRecipe.Mode.UNWAX) {
			return FirecrackerWaterproof.applyCoating(stack);
		} else if (mode == DynamicTagCraftingRecipe.Mode.FIREWORK_UNLOAD) {
			ModDataComponents.FIREWORKS.set(stack, exampleFireworks());
		}
		return stack;
	}

	private static Stream<Item> taggedItems(TagKey<Item> tag) {
		return BuiltInRegistries.ITEM.getTag(tag).stream()
				.flatMap(HolderSet.ListBacked::stream)
				.map(Holder::value)
				.filter(item -> item != Items.AIR);
	}

	private static CraftingContainer exampleGrid(List<ItemStack> items) {
		return new TransientCraftingContainer(null, items.size(), 1,
				NonNullList.of(ItemStack.EMPTY, items.toArray(ItemStack[]::new)));
	}

	private static ItemStack dynamicResult(
			DynamicTagCraftingRecipe.Mode mode,
			ItemStack target,
			List<List<ItemStack>> materials) {
		return switch (mode) {
			case WAX -> FirecrackerWaterproof.applyCoating(target);
			case UNWAX -> FirecrackerWaterproof.removeCoating(target);
			case FIREWORK_REPLACE, FIREWORK_MULTI, FIREWORK_UNLOAD -> {
				List<ItemStack> example = new ArrayList<>();
				example.add(target);
				for (List<ItemStack> material : materials) {
					example.add(material.get(0));
				}
				var input = exampleGrid(example);
				yield new FireworkInheritanceRecipe(RingInGoodFortune.identifier("firework_inheritance"), CraftingBookCategory.MISC).assemble(input, EMPTY_LOOKUP);
			}
		};
	}

	private static Fireworks exampleFireworks() {
		CompoundTag redGold = Fireworks.effect(FireworkRocketItem.Shape.BURST,
				IntList.of(0xB02E26, 0xFED83D), IntList.of(), false, false);
		return new Fireworks(1, List.of(redGold));
	}

	private static ItemStack withFireworks(Fireworks fireworks) {
		ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
		ModDataComponents.FIREWORKS.set(stack, fireworks);
		return stack;
	}

	@Override
	public @NotNull ResourceLocation getPluginUid() {
		return RingInGoodFortune.identifier("jei_plugin");
	}

	@Override
	public void registerItemSubtypes(@NotNull ISubtypeRegistration registration) {
		IIngredientSubtypeInterpreter<ItemStack> interpreter =
				(stack, context) -> FirecrackerWaterproof.hasCoating(stack) ? "waxed" : "";
		for (Item item : coatingItems()) {
			registration.registerSubtypeInterpreter(item, interpreter);
		}
	}

	@Override
	public void registerExtraIngredients(IExtraIngredientRegistration registration) {
		registration.addExtraItemStacks(coatingItems().stream()
				.map(ItemStack::new).map(FirecrackerWaterproof::applyCoating).toList());
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new WorldWaxingCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		List<CraftingRecipe> craftingRecipes = new ArrayList<>();
		addDynamicRecipe(craftingRecipes, "waxing/tag", DynamicTagCraftingRecipe.Mode.WAX, ModItemTags.WAXABLE,
				Ingredient.of(ModItemTags.WAXABLE), Ingredient.of(Items.HONEYCOMB));
		addDynamicRecipe(craftingRecipes, "unwaxing/tag", DynamicTagCraftingRecipe.Mode.UNWAX, ModItemTags.UNWAXABLE,
				Ingredient.of(ModItemTags.UNWAXABLE), Ingredient.of(ItemTags.AXES));
		Ingredient fireworks = Ingredient.of(ModItemTags.FIREWORKS);
		Ingredient firstRocket = Ingredient.of( withFireworks(exampleFireworks()));
		CompoundTag blueWhite = Fireworks.effect(FireworkRocketItem.Shape.STAR,
				IntList.of(0x3C44AA, 0xF9FFFE), IntList.of(), false, false);
		Ingredient secondRocket = Ingredient.of(
				withFireworks(new Fireworks(1, List.of(blueWhite))));
		addDynamicRecipe(craftingRecipes, "firework_inheritance/replace", DynamicTagCraftingRecipe.Mode.FIREWORK_REPLACE,
				ModItemTags.FIREWORKS, fireworks, firstRocket);
		addDynamicRecipe(craftingRecipes, "firework_inheritance/multi", DynamicTagCraftingRecipe.Mode.FIREWORK_MULTI,
				ModItemTags.FIREWORKS, fireworks, firstRocket, secondRocket);
		addDynamicRecipe(craftingRecipes, "firework_inheritance/unload", DynamicTagCraftingRecipe.Mode.FIREWORK_UNLOAD,
				ModItemTags.FIREWORKS, fireworks);
		registration.addRecipes(RecipeTypes.CRAFTING, craftingRecipes);

		List<Item> worldCoatable = FirecrackerWaterproof.worldCoatableItems();
		List<ItemStack> worldItems = Stream.concat(taggedItems(ModItemTags.FIRECRACKERS), taggedItems(ModItemTags.FIREWORKS))
				.distinct().filter(worldCoatable::contains).map(ItemStack::new).toList();
		if (!worldItems.isEmpty()) {
			List<ItemStack> waxedWorldItems = worldItems.stream().map(FirecrackerWaterproof::applyCoating).toList();
			registration.addRecipes(WorldWaxingCategory.RECIPE_TYPE, List.of(
					new WorldWaxingRecipe(worldItems, Ingredient.of(Items.HONEYCOMB), waxedWorldItems,
							WorldWaxingCategory.WAX_HINT_KEY),
					new WorldWaxingRecipe(waxedWorldItems, Ingredient.of(ItemTags.AXES), worldItems,
							WorldWaxingCategory.UNWAX_HINT_KEY)));
		}
	}

	@Override
	public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
		registration.getCraftingCategory().addCategoryExtension(DynamicTagCraftingRecipe.class,
				recipe -> new ICraftingCategoryExtension() {
					@Override
					public void setRecipe(
							@NotNull IRecipeLayoutBuilder builder,
							@NotNull ICraftingGridHelper grid,
							@NotNull IFocusGroup focuses) {
						List<ItemStack> targets = taggedItems(recipe.targetTag()).map(ItemStack::new)
								.map(stack -> displayTarget(recipe.mode(), stack))
								.filter(stack -> recipe.mode() != DynamicTagCraftingRecipe.Mode.WAX
										|| !FirecrackerWaterproof.hasCoating(stack)).toList();
						List<List<ItemStack>> materials = recipe.getIngredients().stream().skip(1)
								.map(RingInGoodFortuneJeiPlugin::stacks).toList();
						List<ItemStack> results = targets.stream()
								.map(target -> dynamicResult(recipe.mode(), target, materials)).toList();
						var targetSlot = builder.addInputSlot(1, 19).addItemStacks(targets);
						for (int index = 0; index < materials.size(); index++) {
							builder.addInputSlot(19 + 18 * index, 19).addItemStacks(materials.get(index));
						}
						var output = grid.createAndSetOutputs(builder, results);
						builder.createFocusLink(targetSlot, output);
						builder.setShapeless();
						if (recipe.mode() == DynamicTagCraftingRecipe.Mode.FIREWORK_UNLOAD && !targets.isEmpty()) {
							var example = exampleGrid(List.of(targets.get(0)));
							ItemStack returnedRocket = new FireworkInheritanceRecipe(RingInGoodFortune.identifier("firework_inheritance"), CraftingBookCategory.MISC)
									.getRemainingItems(example).get(0);
							builder.addOutputSlot(95, 39).setStandardSlotBackground().addItemStack(returnedRocket);
						}
					}
				});
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addRecipeCatalysts(WorldWaxingCategory.RECIPE_TYPE, Items.HONEYCOMB);
	}
}
