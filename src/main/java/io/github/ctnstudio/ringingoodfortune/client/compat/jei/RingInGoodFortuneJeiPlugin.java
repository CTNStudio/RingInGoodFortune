package io.github.ctnstudio.ringingoodfortune.client.compat.jei;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import io.github.ctnstudio.ringingoodfortune.registry.ModItemTags;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import it.unimi.dsi.fastutil.ints.IntList;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.registration.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@JeiPlugin
public final class RingInGoodFortuneJeiPlugin implements IModPlugin {

	private static void addDynamicRecipe(
			List<RecipeHolder<CraftingRecipe>> recipes,
			String path,
			DynamicTagCraftingRecipe.Mode mode,
			TagKey<Item> targetTag,
			Ingredient... ingredients) {
		if (taggedItems(targetTag).findAny().isEmpty()
				|| Arrays.stream(ingredients).skip(1).anyMatch(ingredient -> stacks(ingredient).isEmpty())) {
			return;
		}
		Identifier id = RingInGoodFortune.identifier(path);
		recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), new DynamicTagCraftingRecipe(mode, targetTag, List.of(ingredients))));
	}

	private static List<ItemStack> stacks(Ingredient ingredient) {
		return ingredient.items().map(holder -> new ItemStack(holder.value())).filter(stack -> !stack.isEmpty()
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
			stack.set(DataComponents.FIREWORKS, exampleFireworks());
		}
		return stack;
	}

	private static Stream<Item> taggedItems(TagKey<Item> tag) {
		return BuiltInRegistries.ITEM.get(tag).stream()
				.flatMap(HolderSet.ListBacked::stream)
				.map(Holder::value)
				.filter(item -> item != Items.AIR);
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
					example.add(material.getFirst());
				}
				CraftingInput input = CraftingInput.of(example.size(), 1, example);
				yield new FireworkInheritanceRecipe().assemble(input);
			}
		};
	}

	private static Fireworks exampleFireworks() {
		FireworkExplosion redGold = new FireworkExplosion(FireworkExplosion.Shape.BURST,
				IntList.of(0xB02E26, 0xFED83D), IntList.of(), false, false);
		return new Fireworks(1, List.of(redGold));
	}

	private static ItemStack withFireworks(Fireworks fireworks) {
		ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
		stack.set(DataComponents.FIREWORKS, fireworks);
		return stack;
	}

	@Override
	public @NotNull Identifier getPluginUid() {
		return RingInGoodFortune.identifier("jei_plugin");
	}

	@Override
	public void registerItemSubtypes(@NotNull ISubtypeRegistration registration) {
		ISubtypeInterpreter<ItemStack> interpreter = new ISubtypeInterpreter<>() {
			@Override
			public @Nullable Object getSubtypeData(@NotNull ItemStack ingredient, @NotNull UidContext context) {
				return FirecrackerWaterproof.hasCoating(ingredient) ? Boolean.TRUE : null;
			}
		};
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
		List<RecipeHolder<CraftingRecipe>> craftingRecipes = new ArrayList<>();
		addDynamicRecipe(craftingRecipes, "waxing/tag", DynamicTagCraftingRecipe.Mode.WAX, ModItemTags.WAXABLE,
				Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ModItemTags.WAXABLE)), Ingredient.of(Items.HONEYCOMB));
		addDynamicRecipe(craftingRecipes, "unwaxing/tag", DynamicTagCraftingRecipe.Mode.UNWAX, ModItemTags.UNWAXABLE,
				Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ModItemTags.UNWAXABLE)), Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ItemTags.AXES)));
		Ingredient fireworks = Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ModItemTags.FIREWORKS));
		Ingredient firstRocket = DataComponentIngredient.of(false, withFireworks(exampleFireworks()));
		FireworkExplosion blueWhite = new FireworkExplosion(FireworkExplosion.Shape.STAR,
				IntList.of(0x3C44AA, 0xF9FFFE), IntList.of(), false, false);
		Ingredient secondRocket = DataComponentIngredient.of(false,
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
					new WorldWaxingRecipe(waxedWorldItems, Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ItemTags.AXES)), worldItems,
							WorldWaxingCategory.UNWAX_HINT_KEY)));
		}
	}

	@Override
	public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
		registration.getCraftingCategory().addExtension(DynamicTagCraftingRecipe.class,
				new ICraftingCategoryExtension<DynamicTagCraftingRecipe>() {
					@Override
					public List<SlotDisplay> getIngredients(RecipeHolder<DynamicTagCraftingRecipe> holder) {
						return holder.value().materials().stream().map(Ingredient::display).toList();
					}

					@Override
					public void setRecipe(
							@NotNull RecipeHolder<DynamicTagCraftingRecipe> holder,
							@NotNull IRecipeLayoutBuilder builder,
							@NotNull ICraftingGridHelper grid,
							@NotNull IFocusGroup focuses) {
						DynamicTagCraftingRecipe recipe = holder.value();
						List<ItemStack> targets = taggedItems(recipe.targetTag()).map(ItemStack::new)
								.map(stack -> displayTarget(recipe.mode(), stack))
								.filter(stack -> recipe.mode() != DynamicTagCraftingRecipe.Mode.WAX
										|| !FirecrackerWaterproof.hasCoating(stack)).toList();
						List<List<ItemStack>> materials = recipe.materials().stream().skip(1)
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
							CraftingInput example = CraftingInput.of(1, 1, List.of(targets.getFirst()));
							ItemStack returnedRocket = new FireworkInheritanceRecipe()
									.getRemainingItems(example).getFirst();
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
