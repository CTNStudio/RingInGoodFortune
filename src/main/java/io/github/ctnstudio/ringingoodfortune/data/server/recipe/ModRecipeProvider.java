package io.github.ctnstudio.ringingoodfortune.data.server.recipe;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import io.github.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import io.github.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public final class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        buildFestivalPrepRecipes(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER.get())
                .requires(Items.PAPER)
                .requires(Items.RED_DYE)
                .requires(Items.BAMBOO)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WATER_FIRECRACKER.get())
                .requires(Items.PAPER)
                .requires(Items.RED_DYE)
                .requires(Items.BAMBOO)
                .requires(Items.GUNPOWDER)
                .requires(Items.DRIED_KELP)
                .unlockedBy("has_dried_kelp", has(Items.DRIED_KELP))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MATCH_CRACKER.get(), 2)
                .requires(Items.PAPER)
                .requires(Items.RED_DYE)
                .requires(Items.STICK)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TWO_STAGE_FIRECRACKER.get())
                .requires(Items.PAPER)
                .requires(Items.RED_DYE)
                .requires(Items.BAMBOO)
                .requires(Items.GUNPOWDER, 2)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SNAP_CRACKER.get(), 4)
                .requires(Items.PAPER)
                .requires(Items.SAND)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SPARKLER.get(), 2)
                .pattern(" G ")
                .pattern(" N ")
                .pattern(" S ")
                .define('G', Items.GUNPOWDER)
                .define('N', Items.GOLD_NUGGET)
                .define('S', Items.STICK)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FESTIVAL_FIREWORK.get())
                .pattern("PRP")
                .pattern("PGP")
                .pattern("BGB")
                .define('P', Items.PAPER)
                .define('R', Items.RED_DYE)
                .define('G', Items.GUNPOWDER)
                .define('B', Items.BAMBOO)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BIG_FIREWORK.get())
                .pattern("GRG")
                .pattern("PFP")
                .pattern("BGB")
                .define('G', Items.GUNPOWDER)
                .define('R', Items.RED_DYE)
                .define('P', Items.PAPER)
                .define('F', ModItems.FESTIVAL_FIREWORK.get())
                .define('B', Items.BAMBOO)
                .unlockedBy("has_festival_firework", has(ModItems.FESTIVAL_FIREWORK.get()))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.IRON_BASIN.get())
                .pattern("P P")
                .pattern("PPP")
                .define('P', Items.HEAVY_WEIGHTED_PRESSURE_PLATE)
                .unlockedBy("has_heavy_weighted_pressure_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LIGHTER.get())
                .pattern("IF")
                .pattern("IR")
                .define('I', Items.IRON_INGOT)
                .define('F', Items.FLINT)
                .define('R', Items.RED_DYE)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_STRING.get())
                .requires(ModItems.FIRECRACKER.get(), 3)
                .requires(Items.STRING)
                .unlockedBy("has_firecracker", has(ModItems.FIRECRACKER.get()))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.EXPLOSIVE_BAMBOO.get())
                .requires(Items.BAMBOO, 2)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_bamboo", has(Items.BAMBOO))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FUSE.get(), 8)
                .requires(Items.STRING)
                .requires(Items.GUNPOWDER)
                .requires(Items.PAPER)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FAST_FUSE.get(), 4)
                .requires(ModItems.FUSE.get(), 4)
                .requires(Items.REDSTONE)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_fuse", has(ModItems.FUSE.get()))
                .save(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.STRONG_FUSE.get(), 4)
                .requires(ModItems.FAST_FUSE.get(), 4)
                .requires(Items.BLAZE_POWDER)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_fast_fuse", has(ModItems.FAST_FUSE.get()))
                .save(recipeOutput);

        SpecialRecipeBuilder.special(WaxingRecipe::new)
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "waxing").toString());
        SpecialRecipeBuilder.special(UnwaxingRecipe::new)
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "unwaxing").toString());
        SpecialRecipeBuilder.special(FireworkInheritanceRecipe::new)
                .save(recipeOutput, ResourceLocation.fromNamespaceAndPath(RingInGoodFortune.MOD_ID, "firework_inheritance").toString());
    }

    private void buildFestivalPrepRecipes(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.LABA_PORRIDGE.get())
                .requires(Items.WHEAT)
                .requires(Items.BEETROOT)
                .requires(Items.BOWL)
                .unlockedBy("has_bowl", has(Items.BOWL))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.LABA_GARLIC.get())
                .requires(Items.ALLIUM)
                .requires(Items.SUGAR)
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_allium", has(Items.ALLIUM))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.KITCHEN_GOD_CANDY.get())
                .requires(Items.WHEAT)
                .requires(Items.SUGAR)
                .unlockedBy("has_sugar", has(Items.SUGAR))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FESTIVAL_GUIDE.get())
                .requires(Items.BOOK)
                .requires(Items.RED_DYE)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(output);
    }
}
