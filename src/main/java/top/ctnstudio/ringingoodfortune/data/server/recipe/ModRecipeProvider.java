package top.ctnstudio.ringingoodfortune.data.server.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.recipe.FireworkInheritanceRecipe;
import top.ctnstudio.ringingoodfortune.common.recipe.UnwaxingRecipe;
import top.ctnstudio.ringingoodfortune.common.recipe.WaxingRecipe;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

import java.util.concurrent.CompletableFuture;

public final class ModRecipeProvider extends RecipeProvider {
	private ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
		super(registries, output);
	}

	@Override
	protected void buildRecipes() {
		buildFestivalPrepRecipes();

		shapeless(RecipeCategory.MISC, RGFItems.FIRECRACKER.get())
				.requires(Items.PAPER)
				.requires(Items.RED_DYE)
				.requires(Items.BAMBOO)
				.requires(Items.GUNPOWDER)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.WATER_FIRECRACKER.get())
				.requires(Items.PAPER)
				.requires(Items.RED_DYE)
				.requires(Items.BAMBOO)
				.requires(Items.GUNPOWDER)
				.requires(Items.DRIED_KELP)
				.unlockedBy("has_dried_kelp", has(Items.DRIED_KELP))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.MATCH_CRACKER.get(), 2)
				.requires(Items.PAPER)
				.requires(Items.RED_DYE)
				.requires(Items.STICK)
				.requires(Items.GUNPOWDER)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.TWO_STAGE_FIRECRACKER.get())
				.requires(Items.PAPER)
				.requires(Items.RED_DYE)
				.requires(Items.BAMBOO)
				.requires(Items.GUNPOWDER, 2)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.SNAP_CRACKER.get(), 4)
				.requires(Items.PAPER)
				.requires(Items.SAND)
				.requires(Items.GUNPOWDER)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shaped(RecipeCategory.MISC, RGFItems.SPARKLER.get(), 2)
				.pattern(" G ")
				.pattern(" N ")
				.pattern(" S ")
				.define('G', Items.GUNPOWDER)
				.define('N', Items.GOLD_NUGGET)
				.define('S', Items.STICK)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shaped(RecipeCategory.MISC, RGFItems.FESTIVAL_FIREWORK.get())
				.pattern("PRP")
				.pattern("PGP")
				.pattern("BGB")
				.define('P', Items.PAPER)
				.define('R', Items.RED_DYE)
				.define('G', Items.GUNPOWDER)
				.define('B', Items.BAMBOO)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shaped(RecipeCategory.MISC, RGFItems.BIG_FIREWORK.get())
				.pattern("GRG")
				.pattern("PFP")
				.pattern("BGB")
				.define('G', Items.GUNPOWDER)
				.define('R', Items.RED_DYE)
				.define('P', Items.PAPER)
				.define('F', RGFItems.FESTIVAL_FIREWORK.get())
				.define('B', Items.BAMBOO)
				.unlockedBy("has_festival_firework", has(RGFItems.FESTIVAL_FIREWORK.get()))
				.save(output);

		shaped(RecipeCategory.MISC, RGFItems.IRON_BASIN.get())
				.pattern("P P")
				.pattern("PPP")
				.define('P', Items.HEAVY_WEIGHTED_PRESSURE_PLATE)
				.unlockedBy("has_heavy_weighted_pressure_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
				.save(output);

		shaped(RecipeCategory.TOOLS, RGFItems.LIGHTER.get())
				.pattern("IF")
				.pattern("IR")
				.define('I', Items.IRON_INGOT)
				.define('F', Items.FLINT)
				.define('R', Items.RED_DYE)
				.unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.FIRECRACKER_STRING.get())
				.requires(RGFItems.FIRECRACKER.get(), 3)
				.requires(Items.STRING)
				.unlockedBy("has_firecracker", has(RGFItems.FIRECRACKER.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.EXPLOSIVE_BAMBOO.get())
				.requires(Items.BAMBOO, 2)
				.requires(Items.GUNPOWDER)
				.unlockedBy("has_bamboo", has(Items.BAMBOO))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.FUSE.get(), 8)
				.requires(Items.STRING)
				.requires(Items.GUNPOWDER)
				.requires(Items.PAPER)
				.unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.FAST_FUSE.get(), 4)
				.requires(RGFItems.FUSE.get(), 4)
				.requires(Items.REDSTONE)
				.requires(Items.GUNPOWDER)
				.unlockedBy("has_fuse", has(RGFItems.FUSE.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.STRONG_FUSE.get(), 4)
				.requires(RGFItems.FAST_FUSE.get(), 4)
				.requires(Items.BLAZE_POWDER)
				.requires(Items.GUNPOWDER)
				.unlockedBy("has_fast_fuse", has(RGFItems.FAST_FUSE.get()))
				.save(output);

		SpecialRecipeBuilder.special(WaxingRecipe::new)
				.save(output, RingInGoodFortune.id("waxing").toString());
		SpecialRecipeBuilder.special(UnwaxingRecipe::new)
				.save(output, RingInGoodFortune.id("unwaxing").toString());
		SpecialRecipeBuilder.special(FireworkInheritanceRecipe::new)
				.save(output, RingInGoodFortune.id("firework_inheritance").toString());
	}

	private void buildFestivalPrepRecipes() {
		shapeless(RecipeCategory.FOOD, RGFItems.LABA_PORRIDGE.get())
				.requires(Items.WHEAT)
				.requires(Items.BEETROOT)
				.requires(Items.BOWL)
				.unlockedBy("has_bowl", has(Items.BOWL))
				.save(output);

		shapeless(RecipeCategory.FOOD, RGFItems.LABA_GARLIC.get())
				.requires(Items.ALLIUM)
				.requires(Items.SUGAR)
				.requires(Items.GLASS_BOTTLE)
				.unlockedBy("has_allium", has(Items.ALLIUM))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.KITCHEN_GOD_CANDY.get())
				.requires(Items.WHEAT)
				.requires(Items.SUGAR)
				.unlockedBy("has_sugar", has(Items.SUGAR))
				.save(output);

		shapeless(RecipeCategory.MISC, RGFItems.FESTIVAL_GUIDE.get())
				.requires(Items.BOOK)
				.requires(Items.RED_DYE)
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
