package io.github.ctnstudio.ringingoodfortune.client.compat.jei;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public final class RingInGoodFortuneJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        ISubtypeInterpreter<ItemStack> interpreter = new ISubtypeInterpreter<>() {
            @Override
            public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
                return FirecrackerWaterproof.hasCoating(ingredient) ? Boolean.TRUE : null;
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
                return FirecrackerWaterproof.hasCoating(ingredient) ? "waxed" : "";
            }
        };
        for (Item item : FirecrackerWaterproof.coatableItems()) {
            registration.registerSubtypeInterpreter(item, interpreter);
        }
    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        registration.addExtraItemStacks(FirecrackerWaterproof.coatableItems().stream()
                .map(ItemStack::new).map(FirecrackerWaterproof::applyCoating).toList());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new WorldWaxingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Ingredient honeycomb = Ingredient.of(Items.HONEYCOMB);
        Ingredient axe = Ingredient.of(ItemTags.AXES);
        List<RecipeHolder<CraftingRecipe>> craftingRecipes = new ArrayList<>();
        for (Item item : FirecrackerWaterproof.coatableItems()) {
            ItemStack uncoated = new ItemStack(item);
            ItemStack coated = FirecrackerWaterproof.applyCoating(uncoated);
            String itemPath = BuiltInRegistries.ITEM.getKey(item).getPath();
            craftingRecipes.add(craftingRecipe("waxing/" + itemPath, Ingredient.of(item), honeycomb, coated));
            craftingRecipes.add(craftingRecipe("unwaxing/" + itemPath, DataComponentIngredient.of(false, coated), axe, uncoated));
        }
        registration.addRecipes(RecipeTypes.CRAFTING, craftingRecipes);

        List<WorldWaxingRecipe> worldRecipes = new ArrayList<>();
        for (Item item : FirecrackerWaterproof.worldCoatableItems()) {
            ItemStack uncoated = new ItemStack(item);
            ItemStack coated = FirecrackerWaterproof.applyCoating(uncoated);
            worldRecipes.add(new WorldWaxingRecipe(uncoated, honeycomb, coated, WorldWaxingCategory.WAX_HINT_KEY));
            worldRecipes.add(new WorldWaxingRecipe(coated, axe, uncoated, WorldWaxingCategory.UNWAX_HINT_KEY));
        }
        registration.addRecipes(WorldWaxingCategory.RECIPE_TYPE, worldRecipes);
    }

    private static RecipeHolder<CraftingRecipe> craftingRecipe(String path, Ingredient target, Ingredient tool, ItemStack result) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, path);
        return new RecipeHolder<>(id, new ShapelessRecipe("", CraftingBookCategory.MISC, result,
                NonNullList.of(Ingredient.EMPTY, target, tool)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(WorldWaxingCategory.RECIPE_TYPE, Items.HONEYCOMB);
    }
}
