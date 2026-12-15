package top.ctnstudio.yearecho.data.server.recipe;

import top.ctnstudio.yearecho.common.recipe.StickyFirecrackerRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.recipe.UnwaxingRecipe;
import top.ctnstudio.yearecho.common.recipe.WaxingRecipe;
import top.ctnstudio.yearecho.registry.YearEchoItems;

import java.util.concurrent.CompletableFuture;

public final class ModRecipeProvider extends RecipeProvider {
	public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {
		buildFestivalPrepRecipes(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIREWORK_RACK.get())
				.requires(Items.STICK)
				.requires(Items.STICK)
				.requires(Items.IRON_INGOT)
				.unlockedBy("has_material", has(Items.IRON_INGOT))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIREWORK_WORKBENCH.get())
				.requires(Items.CRAFTING_TABLE)
				.requires(Items.PAPER)
				.requires(Items.FIREWORK_ROCKET)
				.unlockedBy("has_material", has(Items.FIREWORK_ROCKET))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIREWORK_TUBE_LONG.get())
				.requires(Items.BAMBOO)
				.requires(Items.PAPER)
				.requires(YearEchoItems.FIREWORK_TUBE_NORMAL.get())
				.unlockedBy("has_material", has(YearEchoItems.FIREWORK_TUBE_NORMAL.get()))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIRECRACKER_NORMAL.get())
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Items.BAMBOO)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIRECRACKER_MATCH.get(), 2)
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Tags.Items.RODS_WOODEN)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIRECRACKER_TWO_STAGE.get())
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Items.BAMBOO)
				.requires(Tags.Items.GUNPOWDERS)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIRECRACKER_SNAP.get(), 4)
				.requires(Items.PAPER)
				.requires(Tags.Items.SANDS_COLORLESS)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, YearEchoItems.FIREWORK_SPARKLER.get(), 2)
				.pattern(" G ")
				.pattern(" N ")
				.pattern(" S ")
				.define('G', Tags.Items.GUNPOWDERS)
				.define('N', Tags.Items.NUGGETS_GOLD)
				.define('S', Tags.Items.RODS_WOODEN)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, YearEchoItems.FIREWORK_TUBE_NORMAL.get())
				.pattern("PRP")
				.pattern("PGP")
				.pattern("BGB")
				.define('P', Items.PAPER)
				.define('R', Tags.Items.DYES_RED)
				.define('G', Tags.Items.GUNPOWDERS)
				.define('B', Items.BAMBOO)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, YearEchoItems.FIREWORK_TUBE_LARGE.get())
				.pattern("GRG")
				.pattern("PFP")
				.pattern("BGB")
				.define('G', Tags.Items.GUNPOWDERS)
				.define('R', Tags.Items.DYES_RED)
				.define('P', Items.PAPER)
				.define('F', YearEchoItems.FIREWORK_TUBE_NORMAL.get())
				.define('B', Items.BAMBOO)
				.unlockedBy("has_festival_firework", has(YearEchoItems.FIREWORK_TUBE_NORMAL.get()))
				.save(recipeOutput);

		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, YearEchoItems.IRON_BASIN.get())
				.pattern("P P")
				.pattern("PPP")
				.define('P', Items.HEAVY_WEIGHTED_PRESSURE_PLATE)
				.unlockedBy("has_heavy_weighted_pressure_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
				.save(recipeOutput);

		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, YearEchoItems.BROOM.get())
				.pattern(" S ")
				.pattern(" S ")
				.pattern("WWW")
				.define('S', Items.STICK)
				.define('W', Items.WHEAT)
				.unlockedBy("has_wheat", has(Items.WHEAT))
				.save(recipeOutput);

		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, YearEchoItems.LIGHTER.get())
				.pattern("IF")
				.pattern("IR")
				.define('I', Tags.Items.INGOTS_IRON)
				.define('F', Items.FLINT)
				.define('R', Tags.Items.DYES_RED)
				.unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FIRECRACKER_CHAIN.get())
				.requires(YearEchoItems.FIRECRACKER_NORMAL.get(), 3)
				.requires(Tags.Items.STRINGS)
				.unlockedBy("has_firecracker", has(YearEchoItems.FIRECRACKER_NORMAL.get()))
				.save(recipeOutput);


		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FUSE.get(), 8)
				.requires(Tags.Items.STRINGS)
				.requires(Tags.Items.GUNPOWDERS)
				.requires(Items.PAPER)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FAST_FUSE.get(), 4)
				.requires(YearEchoItems.FUSE.get(), 4)
				.requires(Tags.Items.DUSTS_REDSTONE)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_fuse", has(YearEchoItems.FUSE.get()))
				.save(recipeOutput);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.STRONG_FUSE.get(), 4)
				.requires(YearEchoItems.FAST_FUSE.get(), 4)
				.requires(Items.BLAZE_POWDER)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_fast_fuse", has(YearEchoItems.FAST_FUSE.get()))
				.save(recipeOutput);

		SpecialRecipeBuilder.special(StickyFirecrackerRecipe::new)
				.save(recipeOutput, YearEcho.id("sticky_firecracker").toString());
		SpecialRecipeBuilder.special(WaxingRecipe::new)
				.save(recipeOutput, YearEcho.id("waxing").toString());
		SpecialRecipeBuilder.special(UnwaxingRecipe::new)
				.save(recipeOutput, YearEcho.id("unwaxing").toString());
	}

	private void buildFestivalPrepRecipes(RecipeOutput output) {
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, YearEchoItems.LABA_PORRIDGE.get())
				.requires(Tags.Items.CROPS_WHEAT)
				.requires(Tags.Items.CROPS_BEETROOT)
				.requires(Items.BOWL)
				.unlockedBy("has_bowl", has(Items.BOWL))
				.save(output);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, YearEchoItems.LABA_GARLIC.get())
				.requires(Items.ALLIUM)
				.requires(Items.SUGAR)
				.requires(Items.GLASS_BOTTLE)
				.unlockedBy("has_allium", has(Items.ALLIUM))
				.save(output);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.KITCHEN_GOD_CANDY.get())
				.requires(Tags.Items.CROPS_WHEAT)
				.requires(Items.SUGAR)
				.unlockedBy("has_sugar", has(Items.SUGAR))
				.save(output);

		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, YearEchoItems.FESTIVAL_GUIDE.get())
				.requires(Items.BOOK)
				.requires(Tags.Items.DYES_RED)
				.unlockedBy("has_book", has(Items.BOOK))
				.save(output);
	}
}
