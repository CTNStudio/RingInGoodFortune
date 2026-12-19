package top.ctnstudio.yearecho.data.server.recipe;

import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.recipe.StickyFirecrackerRecipe;
import top.ctnstudio.yearecho.common.recipe.UnwaxingRecipe;
import top.ctnstudio.yearecho.common.recipe.WaxingRecipe;
import top.ctnstudio.yearecho.registry.ModItems;

import java.util.concurrent.CompletableFuture;

public final class ModRecipeProvider extends RecipeProvider {
	private ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
		super(registries, output);
	}

	@Override
	protected void buildRecipes() {
		buildFestivalPrepRecipes();

		shapeless(RecipeCategory.MISC, ModItems.FIREWORK_RACK.get())
				.requires(Items.STICK)
				.requires(Items.STICK)
				.requires(Items.IRON_INGOT)
				.unlockedBy("has_material", has(Items.IRON_INGOT))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIREWORK_WORKBENCH.get())
				.requires(Items.CRAFTING_TABLE)
				.requires(Items.PAPER)
				.requires(Items.FIREWORK_ROCKET)
				.unlockedBy("has_material", has(Items.FIREWORK_ROCKET))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIREWORK_TUBE_LONG.get())
				.requires(Items.BAMBOO)
				.requires(Items.PAPER)
				.requires(ModItems.FIREWORK_TUBE_NORMAL.get())
				.unlockedBy("has_material", has(ModItems.FIREWORK_TUBE_NORMAL.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_NORMAL.get())
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Items.BAMBOO)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_MATCH.get(), 2)
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Tags.Items.RODS_WOODEN)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_TWO_STAGE.get())
				.requires(Items.PAPER)
				.requires(Tags.Items.DYES_RED)
				.requires(Items.BAMBOO)
				.requires(Tags.Items.GUNPOWDERS)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_SNAP.get(), 4)
				.requires(Items.PAPER)
				.requires(Tags.Items.SANDS_COLORLESS)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.FIREWORK_SPARKLER.get(), 2)
				.pattern(" G ")
				.pattern(" N ")
				.pattern(" S ")
				.define('G', Tags.Items.GUNPOWDERS)
				.define('N', Tags.Items.NUGGETS_GOLD)
				.define('S', Tags.Items.RODS_WOODEN)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.FIREWORK_TUBE_NORMAL.get())
				.pattern("PRP")
				.pattern("PGP")
				.pattern("BGB")
				.define('P', Items.PAPER)
				.define('R', Tags.Items.DYES_RED)
				.define('G', Tags.Items.GUNPOWDERS)
				.define('B', Items.BAMBOO)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.FIREWORK_TUBE_LARGE.get())
				.pattern("GRG")
				.pattern("PFP")
				.pattern("BGB")
				.define('G', Tags.Items.GUNPOWDERS)
				.define('R', Tags.Items.DYES_RED)
				.define('P', Items.PAPER)
				.define('F', ModItems.FIREWORK_TUBE_NORMAL.get())
				.define('B', Items.BAMBOO)
				.unlockedBy("has_festival_firework", has(ModItems.FIREWORK_TUBE_NORMAL.get()))
				.save(output);

		shaped(RecipeCategory.MISC, ModItems.IRON_BASIN.get())
				.pattern("P P")
				.pattern("PPP")
				.define('P', Items.HEAVY_WEIGHTED_PRESSURE_PLATE)
				.unlockedBy("has_heavy_weighted_pressure_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
				.save(output);

		shaped(RecipeCategory.TOOLS, ModItems.GRAIN_SHOVEL.get())
				.pattern("III").pattern(" I ").pattern(" S ").define('I', Items.IRON_INGOT).define('S', Items.STICK)
				.unlockedBy("has_iron", has(Items.IRON_INGOT)).save(output);
		shaped(RecipeCategory.TOOLS, ModItems.DUSTPAN.get())
				.pattern(" S ").pattern("I I").pattern("WWW").define('I', Items.IRON_NUGGET)
				.define('S', Items.STICK).define('W', Items.OAK_SLAB)
				.unlockedBy("has_slab", has(Items.OAK_SLAB)).save(output);
		shaped(RecipeCategory.DECORATIONS, ModItems.TRASH_BIN.get())
				.pattern("I I").pattern("I I").pattern("WWW").define('I', Items.IRON_INGOT).define('W', Items.OAK_SLAB)
				.unlockedBy("has_iron", has(Items.IRON_INGOT)).save(output);

		shaped(RecipeCategory.TOOLS, ModItems.BROOM.get())
				.pattern(" S ")
				.pattern(" S ")
				.pattern("WWW")
				.define('S', Items.STICK)
				.define('W', Items.WHEAT)
				.unlockedBy("has_wheat", has(Items.WHEAT))
				.save(output);

		shaped(RecipeCategory.TOOLS, ModItems.LIGHTER.get())
				.pattern("IF")
				.pattern("IR")
				.define('I', Tags.Items.INGOTS_IRON)
				.define('F', Items.FLINT)
				.define('R', Tags.Items.DYES_RED)
				.unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.FIRECRACKER_CHAIN.get())
				.requires(ModItems.FIRECRACKER_NORMAL.get(), 3)
				.requires(Tags.Items.STRINGS)
				.unlockedBy("has_firecracker", has(ModItems.FIRECRACKER_NORMAL.get()))
				.save(output);


		shapeless(RecipeCategory.MISC, ModItems.GREEN_FUSE.get(), 8)
				.requires(Tags.Items.STRINGS)
				.requires(Tags.Items.GUNPOWDERS)
				.requires(Items.PAPER)
				.unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.YELLOW_FUSE.get(), 4)
				.requires(ModItems.GREEN_FUSE.get(), 4)
				.requires(Tags.Items.DUSTS_REDSTONE)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_green_fuse", has(ModItems.GREEN_FUSE.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.RED_FUSE.get(), 4)
				.requires(ModItems.YELLOW_FUSE.get(), 4)
				.requires(Items.BLAZE_POWDER)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_yellow_fuse", has(ModItems.YELLOW_FUSE.get()))
				.save(output);

		shapeless(RecipeCategory.MISC, ModItems.WHITE_FUSE.get(), 4)
				.requires(ModItems.RED_FUSE.get(), 4)
				.requires(Items.SUGAR)
				.requires(Tags.Items.GUNPOWDERS)
				.unlockedBy("has_red_fuse", has(ModItems.RED_FUSE.get()))
				.save(output);

		SpecialRecipeBuilder.special(StickyFirecrackerRecipe::new)
				.save(output, YearEcho.identifier("sticky_firecracker").toString());
		SpecialRecipeBuilder.special(WaxingRecipe::new)
				.save(output, YearEcho.identifier("waxing").toString());
		SpecialRecipeBuilder.special(UnwaxingRecipe::new)
				.save(output, YearEcho.identifier("unwaxing").toString());
	}


	private void festivalRecipe(ItemLike result, int count, ItemLike... ingredients) {
		ShapelessRecipeBuilder recipe = shapeless(RecipeCategory.MISC, result, count);
		for (ItemLike ingredient : ingredients) recipe.requires(ingredient);
		recipe.unlockedBy("has_material", has(ingredients[0])).save(output);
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

		festivalRecipe(ModItems.FIRECRACKER_LARGE.get(), 1, ModItems.FIRECRACKER_NORMAL.get(), ModItems.FIRECRACKER_NORMAL.get(), Items.PAPER);
		festivalRecipe(ModItems.FIRECRACKER_BIG_RED.get(), 1, ModItems.FIRECRACKER_CHAIN.get(), ModItems.FIRECRACKER_CHAIN.get(), ModItems.RED_PAPER.get());
		festivalRecipe(ModItems.SKY_MONKEY.get(), 1, ModItems.FIRECRACKER_NORMAL.get(), Items.STICK, Items.FEATHER);
		festivalRecipe(ModItems.RED_PAPER.get(), 1, Items.PAPER, Items.RED_DYE);
		festivalRecipe(ModItems.WRITING_BRUSH.get(), 1, Items.BAMBOO, Items.FEATHER, Items.INK_SAC);
		festivalRecipe(ModItems.VERTICAL_COUPLET.get(), 2, ModItems.RED_PAPER.get(), ModItems.RED_PAPER.get(), Items.INK_SAC);
		festivalRecipe(ModItems.COUPLET_BANNER.get(), 1, ModItems.RED_PAPER.get(), ModItems.RED_PAPER.get(), Items.GOLD_NUGGET);
		festivalRecipe(ModItems.FU.get(), 1, ModItems.RED_PAPER.get(), Items.INK_SAC);
		festivalRecipe(ModItems.DIAMOND_PAINTING.get(), 1, ModItems.RED_PAPER.get(), Items.PAPER);
		festivalRecipe(ModItems.PAPER_CUT.get(), 1, ModItems.RED_PAPER.get(), Items.RED_DYE);
		festivalRecipe(ModItems.QIN_QIONG_PRINT.get(), 1, ModItems.RED_PAPER.get(), Items.PAPER, Items.IRON_NUGGET);
		festivalRecipe(ModItems.YUCHI_GONG_PRINT.get(), 1, ModItems.RED_PAPER.get(), Items.PAPER, Items.CHARCOAL);
		festivalRecipe(ModItems.ZHONG_KUI_PRINT.get(), 1, ModItems.RED_PAPER.get(), Items.PAPER, Items.ROTTEN_FLESH);
		festivalRecipe(ModItems.CAISHEN_PRINT.get(), 1, ModItems.RED_PAPER.get(), Items.PAPER, Items.GOLD_NUGGET);
		festivalRecipe(ModItems.RED_LANTERN.get(), 1, ModItems.RED_PAPER.get(), Items.TORCH, Items.STRING);
		festivalRecipe(ModItems.FESTIVAL_LANTERN.get(), 1, ModItems.RED_PAPER.get(), Items.GLOWSTONE_DUST, Items.STRING);
		festivalRecipe(ModItems.MEDIUM_RED_LANTERN.get(), 1, ModItems.RED_LANTERN.get(), ModItems.RED_LANTERN.get(), Items.BAMBOO);
		festivalRecipe(ModItems.LARGE_RED_LANTERN.get(), 1, ModItems.MEDIUM_RED_LANTERN.get(), ModItems.RED_LANTERN.get(), Items.BAMBOO);
		festivalRecipe(ModItems.MEDIUM_FESTIVAL_LANTERN.get(), 1, ModItems.FESTIVAL_LANTERN.get(), ModItems.FESTIVAL_LANTERN.get(), Items.BAMBOO);
		festivalRecipe(ModItems.LARGE_FESTIVAL_LANTERN.get(), 1, ModItems.MEDIUM_FESTIVAL_LANTERN.get(), ModItems.FESTIVAL_LANTERN.get(), Items.BAMBOO);
		festivalRecipe(ModItems.INCENSE.get(), 3, Items.STICK, Items.CHARCOAL, Items.WHEAT);
		festivalRecipe(ModItems.INCENSE_BURNER.get(), 1, Items.BRICK, Items.BRICK, Items.BOWL);
		festivalRecipe(ModItems.KITCHEN_GOD_ALTAR.get(), 1, Items.SMOKER, ModItems.RED_PAPER.get(), Items.BRICK);
		festivalRecipe(ModItems.CAISHEN_STATUE.get(), 1, ModItems.CAISHEN_PRINT.get(), Items.GOLD_INGOT, Items.STONE);
		festivalRecipe(ModItems.GUZHENG.get(), 1, Items.STRING, Items.STRING, Items.STRING, Items.OAK_SLAB, Items.BAMBOO);
		festivalRecipe(ModItems.GUZHENG_STAND.get(), 1, Items.OAK_SLAB, Items.STICK, Items.STICK);
		festivalRecipe(ModItems.RED_ENVELOPE.get(), 1, ModItems.RED_PAPER.get(), Items.GOLD_NUGGET);
		festivalRecipe(ModItems.COPPER_COIN.get(), 4, Items.COPPER_INGOT, Items.IRON_NUGGET);
		festivalRecipe(ModItems.GOLD_INGOT_SYCEE.get(), 1, Items.GOLD_INGOT, Items.GOLD_INGOT, Items.GOLD_NUGGET);
		festivalRecipe(ModItems.LANTERN_RIDDLE.get(), 1, Items.PAPER, Items.INK_SAC, Items.STRING);
		festivalRecipe(ModItems.IRON_FLOWER.get(), 1, Items.IRON_NUGGET, Items.BLAZE_POWDER, Items.STICK);
		festivalRecipe(ModItems.DRAGON_DANCE.get(), 1, ModItems.RED_PAPER.get(), Items.BAMBOO, Items.STRING, Items.GOLD_NUGGET);
		festivalRecipe(ModItems.LION_DANCE.get(), 1, ModItems.RED_PAPER.get(), Items.BAMBOO, Items.STRING, Items.RED_DYE);
		festivalRecipe(ModItems.WHOLE_FISH.get(), 1, Items.COOKED_COD, Items.CARROT, Items.BOWL);
		festivalRecipe(ModItems.POON_CHOI.get(), 1, Items.COOKED_PORKCHOP, Items.COOKED_CHICKEN, Items.CARROT, Items.BOWL);
		festivalRecipe(ModItems.RICE_CAKE.get(), 1, Items.WHEAT, Items.WHEAT, Items.SUGAR, Items.BOWL);
		festivalRecipe(ModItems.DUMPLING.get(), 3, Items.WHEAT, Items.PORKCHOP, Items.CARROT);
		festivalRecipe(ModItems.CANDY.get(), 2, Items.SUGAR, Items.HONEY_BOTTLE);
		festivalRecipe(ModItems.RED_DATE.get(), 2, Items.SWEET_BERRIES, Items.SUGAR);
		festivalRecipe(ModItems.TANGYUAN.get(), 1, Items.WHEAT, Items.SUGAR, Items.BOWL);
		festivalRecipe(ModItems.YUANXIAO.get(), 1, Items.WHEAT, Items.SUGAR, Items.COCOA_BEANS);
		festivalRecipe(ModItems.BEIJING_SAUCE_PORK.get(), 1, Items.COOKED_PORKCHOP, Items.COCOA_BEANS, Items.ALLIUM);
		festivalRecipe(ModItems.PINE_NUT_CORN.get(), 1, Items.WHEAT, Items.PUMPKIN_SEEDS, Items.CARROT);
		festivalRecipe(ModItems.GINGER_COLA.get(), 1, Items.GLASS_BOTTLE, Items.SUGAR, Items.COCOA_BEANS, Items.CARROT);
		festivalRecipe(ModItems.BRAISED_LIONS_HEAD.get(), 1, Items.COOKED_PORKCHOP, Items.WHEAT, Items.BEETROOT);
		festivalRecipe(ModItems.CANDIED_SWEET_POTATO.get(), 1, Items.BAKED_POTATO, Items.SUGAR, Items.HONEY_BOTTLE);
		festivalRecipe(ModItems.GRANDMAS_PICKLED_GREENS.get(), 1, Items.DRIED_KELP, Items.BEETROOT, Items.BOWL);
		festivalRecipe(ModItems.LANGFANG_PORK_GARLIC_SCAPES.get(), 1, Items.COOKED_PORKCHOP, Items.ALLIUM, Items.CARROT);
		festivalRecipe(ModItems.BAODING_BRAISED_CHICKEN.get(), 1, Items.COOKED_CHICKEN, Items.COCOA_BEANS, Items.ALLIUM);
		festivalRecipe(ModItems.CRISPY_PORK.get(), 1, Items.COOKED_PORKCHOP, Items.WHEAT, Items.EGG);
		festivalRecipe(ModItems.JIANFU_PORK.get(), 1, Items.COOKED_PORKCHOP, Items.BROWN_MUSHROOM, Items.SUGAR);
		festivalRecipe(ModItems.ROAST_CHICKEN.get(), 1, Items.COOKED_CHICKEN, Items.HONEY_BOTTLE);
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
			return "YearEcho Recipes";
		}
	}
}
