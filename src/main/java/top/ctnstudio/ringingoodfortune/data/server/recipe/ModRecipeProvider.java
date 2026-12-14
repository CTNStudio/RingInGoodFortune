package top.ctnstudio.ringingoodfortune.data.server.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import top.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import top.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;
import top.ctnstudio.ringingoodfortune.registry.ModItems;

import java.util.concurrent.CompletableFuture;

public final class ModRecipeProvider extends RecipeProvider {
	private ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
		super(registries, output);
	}

	@Override
	protected void buildRecipes() {
		buildFestivalPrepRecipes();

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER.get())
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Items.BAMBOO)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.MATCH_CRACKER.get(), 2)
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Tags.Items.RODS_WOODEN)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.TWO_STAGE_FIRECRACKER.get())
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Items.BAMBOO)
				.requires(Tags.Items.GUNPOWDERS)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.SNAP_CRACKER.get(), 4)
				.requires(Items.PAPER)
				.requires(Tags.Items.SANDS_COLORLESS)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.SPARKLER.get(), 2)
				.pattern(" G ")
				.pattern(" N ")
				.pattern(" S ")
				.define('G', Tags.Items.GUNPOWDERS)
				.define('N', Tags.Items.NUGGETS_GOLD)
				.define('S', Tags.Items.RODS_WOODEN)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.FESTIVAL_FIREWORK.get())
				.pattern("PRP")
				.pattern("PGP")
				.pattern("BGB")
				.define('P', Items.PAPER)
				.define('R', Tags.Items.DYES_RED)
				.define('G', Tags.Items.GUNPOWDERS)
				.define('B', Items.BAMBOO)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.BIG_FIREWORK.get())
				.pattern("GRG")
				.pattern("PFP")
				.pattern("BGB")
				.define('G', Tags.Items.GUNPOWDERS)
				.define('R', Tags.Items.DYES_RED)
				.define('P', Items.PAPER)
				.define('F', ModItems.FESTIVAL_FIREWORK.get())
				.define('B', Items.BAMBOO)
				.unlockedBy("has_festival_firework", has(ModItems.FESTIVAL_FIREWORK.get()))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.IRON_BASIN.get())
				.pattern("P P")
				.pattern("PPP")
				.define('P', Items.HEAVY_WEIGHTED_PRESSURE_PLATE)
				.unlockedBy("has_heavy_weighted_pressure_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
				.save(output);

		shaped(RecipeCategory.TOOLS, ModItems.LIGHTER.get())
				.pattern("IF")
				.pattern("IR")
				.define('I', Tags.Items.INGOTS_IRON)
				.define('F', Items.FLINT)
				.define('R', Tags.Items.DYES_RED)
				.unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_STRING.get())
				.requires(ModItems.FIRECRACKER.get(), 3)
				.requires(Tags.Items.STRINGS)
				.unlockedBy("has_firecracker", has(ModItems.FIRECRACKER.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.EXPLOSIVE_BAMBOO.get())
				.requires(Items.BAMBOO, 2)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_bamboo", has(Items.BAMBOO))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FUSE.get(), 8)
				.requires(Tags.Items.STRINGS)
				.requires(Tags.Items.GUNPOWDERS)
				.requires(Items.PAPER)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FAST_FUSE.get(), 4)
				.requires(ModItems.FUSE.get(), 4)
				.requires(Tags.Items.DUSTS_REDSTONE)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_fuse", has(ModItems.FUSE.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.STRONG_FUSE.get(), 4)
				.requires(ModItems.FAST_FUSE.get(), 4)
				.requires(Items.BLAZE_POWDER)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_fast_fuse", has(ModItems.FAST_FUSE.get()))
				.save(output);

		SpecialRecipeBuilder.special(WaxingRecipe::new)
				.save(output, RingInGoodFortune.identifier("waxing").toString());
		SpecialRecipeBuilder.special(UnwaxingRecipe::new)
				.save(output, RingInGoodFortune.identifier("unwaxing").toString());
		SpecialRecipeBuilder.special(FireworkInheritanceRecipe::new)
				.save(output, RingInGoodFortune.identifier("firework_inheritance").toString());
	}

	private void buildFestivalPrepRecipes() {
		shapeless(RecipeCategory.FOOD, ModItems.LABA_PORRIDGE.get())
				.requires(Tags.Items.CROPS_WHEAT)
				.requires(Tags.Items.CROPS_BEETROOT)
				.requires(Items.BOWL)
				.unlockedBy("has_bowl", has(Items.BOWL))
				.save(output);

		shapeless(RecipeCategory.FOOD, ModItems.LABA_GARLIC.get())
				.requires(Items.ALLIUM)
				.requires(Items.SUGAR)
				.requires(Items.GLASS_BOTTLE)
				.unlockedBy("has_allium", has(Items.ALLIUM))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.KITCHEN_GOD_CANDY.get())
				.requires(Tags.Items.CROPS_WHEAT)
				.requires(Items.SUGAR)
				.unlockedBy("has_sugar", has(Items.SUGAR))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FESTIVAL_GUIDE.get())
				.requires(Items.BOOK)
				.requires(Tags.Items.DYES_RED)
				.unlockedBy("has_book", has(Items.BOOK))
				.save(output);
	}

	public static final class Runner extends RecipeProvider.Runner {
		public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
			return new ModRecipeProvider(registries, output);
		}

		@Override
		public @NotNull String getName() {
			return "Ring in Good Fortune Recipes";
		}
	}
}
