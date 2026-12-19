package top.ctnstudio.yearecho.registry;

import top.ctnstudio.yearecho.common.gameplay.granular.GrainTool;
import top.ctnstudio.yearecho.common.firework.LongFireworkTubeItem;
import top.ctnstudio.yearecho.common.decoration.ClusterLantern;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.decoration.PaperItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.yearecho.common.item.festival.FestivalFoodItem;
import top.ctnstudio.yearecho.common.item.festival.FestivalGuideItem;
import top.ctnstudio.yearecho.common.item.festival.SkyMonkeyItem;
import top.ctnstudio.yearecho.common.item.festival.RedEnvelopeItem;
import top.ctnstudio.yearecho.common.item.festival.FestivalPerformanceItem;
import top.ctnstudio.yearecho.common.item.festival.LanternRiddleItem;
import top.ctnstudio.yearecho.common.item.festival.ReunionFoodItem;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.yearecho.common.item.firecracker.*;

public final class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, YearEcho.MOD_ID);

	public static final RegistryObject<FirecrackerItem> FIRECRACKER_NORMAL = registerFirecrackerBlockItem(ModBlocks.FIRECRACKER_NORMAL);
	public static final RegistryObject<FirecrackerItem> FIRECRACKER_MATCH = registerFirecrackerBlockItem(ModBlocks.FIRECRACKER_MATCH);
	public static final RegistryObject<BlockItem> FIRECRACKER_TWO_STAGE = registerFirecrackerPropItem(ModBlocks.FIRECRACKER_TWO_STAGE);
	public static final RegistryObject<SnapCrackerItem> FIRECRACKER_SNAP =
			ITEMS.register("firecracker_snap", () -> new SnapCrackerItem(new Item.Properties()));
	public static final RegistryObject<SparklerItem> FIREWORK_SPARKLER =
			ITEMS.register("firework_sparkler", () -> new SparklerItem(new Item.Properties()));
	public static final RegistryObject<BlockItem> FIREWORK_TUBE_NORMAL = registerFirecrackerPropItem(ModBlocks.FIREWORK_TUBE_NORMAL);
	public static final RegistryObject<BlockItem> FIREWORK_TUBE_LARGE = registerFirecrackerPropItem(ModBlocks.FIREWORK_TUBE_LARGE);
	public static final RegistryObject<IronBasinItem> IRON_BASIN = ITEMS.register(
			"iron_basin", () -> new IronBasinItem(new Item.Properties()));
	public static final RegistryObject<LighterItem> LIGHTER = ITEMS.register(
			"lighter",
			() -> new LighterItem(new Item.Properties()));
	public static final RegistryObject<BlockItem> FIRECRACKER_CHAIN = registerFirecrackerPropItem(ModBlocks.FIRECRACKER_CHAIN);
	public static final RegistryObject<BlockItem> GREEN_FUSE = blockItem(ModBlocks.GREEN_FUSE);
	public static final RegistryObject<BlockItem> YELLOW_FUSE = blockItem(ModBlocks.YELLOW_FUSE);
	public static final RegistryObject<BlockItem> RED_FUSE = blockItem(ModBlocks.RED_FUSE);
	public static final RegistryObject<BlockItem> WHITE_FUSE = blockItem(ModBlocks.WHITE_FUSE);

	public static final RegistryObject<FestivalGuideItem> FESTIVAL_GUIDE =
			ITEMS.register("festival_guide", () -> new FestivalGuideItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> LABA_PORRIDGE = ITEMS.register("laba_porridge", () -> new FestivalFoodItem(Items.BOWL,
			new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
					.nutrition(6).saturationMod(0.6F).alwaysEat().build())));
	public static final RegistryObject<Item> LABA_GARLIC = ITEMS.register("laba_garlic", () -> new FestivalFoodItem(Items.GLASS_BOTTLE,
			new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
					.nutrition(3).saturationMod(0.3F).alwaysEat().build())));
	public static final RegistryObject<Item> KITCHEN_GOD_CANDY =
			ITEMS.register("kitchen_god_candy", () -> new Item(new Item.Properties()));

	public static final RegistryObject<Item> FIRECRACKER_LARGE = ITEMS.register("firecracker_large", () -> new Item(new Item.Properties()));
	public static final RegistryObject<SkyMonkeyItem> SKY_MONKEY =
			ITEMS.register("sky_monkey", () -> new SkyMonkeyItem(new Item.Properties()));
	public static final RegistryObject<GrainTool> BROOM = ITEMS.register("broom", GrainTool::new);
	public static final RegistryObject<GrainTool> GRAIN_SHOVEL = ITEMS.register("grain_shovel", GrainTool::new);
	public static final RegistryObject<GrainTool> DUSTPAN = ITEMS.register("dustpan", GrainTool::new);
	public static final RegistryObject<BlockItem> TRASH_BIN = ITEMS.register("trash_bin", () -> new BlockItem(ModBlocks.TRASH_BIN.get(), new Item.Properties()));
	public static final RegistryObject<Item> RED_PAPER = ITEMS.register("red_paper", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> WRITING_BRUSH = ITEMS.register("writing_brush", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GUZHENG = ITEMS.register("guzheng", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SHEET_MUSIC = ITEMS.register("sheet_music", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> DUMPLING = dish("dumpling", 5, 0.6F);
	public static final RegistryObject<Item> CANDY = dish("candy", 1, 0.1F);
	public static final RegistryObject<Item> RED_DATE = dish("red_date", 2, 0.3F);
	public static final RegistryObject<Item> TANGYUAN = dish("tangyuan", 6, 0.6F, Items.BOWL);
	public static final RegistryObject<Item> YUANXIAO = dish("yuanxiao", 6, 0.6F);
	public static final RegistryObject<Item> LANTERN_RIDDLE = ITEMS.register("lantern_riddle",
			() -> new LanternRiddleItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> IRON_FLOWER = ITEMS.register("iron_flower",
			() -> new FestivalPerformanceItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> DRAGON_DANCE = ITEMS.register("dragon_dance",
			() -> new FestivalPerformanceItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> LION_DANCE = ITEMS.register("lion_dance",
			() -> new FestivalPerformanceItem(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> RED_ENVELOPE = ITEMS.register("red_envelope", () -> new RedEnvelopeItem(new Item.Properties()));
	public static final RegistryObject<Item> COPPER_COIN = ITEMS.register("copper_coin", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GOLD_INGOT_SYCEE = ITEMS.register("gold_ingot_sycee", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LUCKY_MONEY = ITEMS.register("lucky_money", () -> new RedEnvelopeItem(new Item.Properties()));
	public static final RegistryObject<Item> LION_DANCE_TOKEN = ITEMS.register("lion_dance_token", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GRANDMAS_PICKLED_GREENS = dish("grandmas_pickled_greens", 4, 0.5F, Items.BOWL);
	public static final RegistryObject<Item> BEIJING_SAUCE_PORK = dish("beijing_sauce_pork", 7, 0.8F);
	public static final RegistryObject<Item> PINE_NUT_CORN = dish("pine_nut_corn", 5, 0.5F);
	public static final RegistryObject<Item> GINGER_COLA = dish("ginger_cola", 3, 0.3F, Items.GLASS_BOTTLE);
	public static final RegistryObject<Item> BRAISED_LIONS_HEAD = dish("braised_lions_head", 8, 0.8F);
	public static final RegistryObject<Item> CANDIED_SWEET_POTATO = dish("candied_sweet_potato", 5, 0.5F);
	public static final RegistryObject<Item> LANGFANG_PORK_GARLIC_SCAPES = dish("langfang_pork_garlic_scapes", 7, 0.7F);
	public static final RegistryObject<Item> BAODING_BRAISED_CHICKEN = dish("baoding_braised_chicken", 8, 0.8F);
	public static final RegistryObject<Item> CRISPY_PORK = dish("crispy_pork", 6, 0.7F);
	public static final RegistryObject<Item> JIANFU_PORK = dish("jianfu_pork", 7, 0.8F);
	public static final RegistryObject<Item> ROAST_CHICKEN = dish("roast_chicken", 8, 0.8F);

	public static final RegistryObject<BlockItem> FIREWORK_RACK = blockItem(ModBlocks.FIREWORK_RACK);
	public static final RegistryObject<BlockItem> FIREWORK_WORKBENCH = blockItem(ModBlocks.FIREWORK_WORKBENCH);
	public static final RegistryObject<LongFireworkTubeItem> FIREWORK_TUBE_LONG =
			ITEMS.register("firework_tube_long", () -> new LongFireworkTubeItem(new Item.Properties()));
	public static final RegistryObject<BlockItem> FIRECRACKER_BIG_RED = blockItem(ModBlocks.FIRECRACKER_BIG_RED);
	public static final RegistryObject<BlockItem> RED_LANTERN = blockItem(ModBlocks.RED_LANTERN);
	public static final RegistryObject<BlockItem> INCENSE_BURNER = blockItem(ModBlocks.INCENSE_BURNER);
	public static final RegistryObject<IncenseItem> INCENSE = ITEMS.register(
			ModBlocks.INCENSE.getId().getPath(), () -> new IncenseItem(ModBlocks.INCENSE.get(),
					new Item.Properties()));
	public static final RegistryObject<BlockItem> PAPER_CUT = blockItem(ModBlocks.PAPER_CUT);
	public static final RegistryObject<BlockItem> VERTICAL_COUPLET = paperItem(ModBlocks.VERTICAL_COUPLET);
	public static final RegistryObject<BlockItem> COUPLET_BANNER = paperItem(ModBlocks.COUPLET_BANNER);
	public static final RegistryObject<BlockItem> FU = paperItem(ModBlocks.FU);
	public static final RegistryObject<BlockItem> DIAMOND_PAINTING = paperItem(ModBlocks.DIAMOND_PAINTING);
	public static final RegistryObject<BlockItem> QIN_QIONG_PRINT = paperItem(ModBlocks.QIN_QIONG_PRINT);
	public static final RegistryObject<BlockItem> YUCHI_GONG_PRINT = paperItem(ModBlocks.YUCHI_GONG_PRINT);
	public static final RegistryObject<BlockItem> ZHONG_KUI_PRINT = paperItem(ModBlocks.ZHONG_KUI_PRINT);
	public static final RegistryObject<BlockItem> CAISHEN_PRINT = paperItem(ModBlocks.CAISHEN_PRINT);
	public static final RegistryObject<BlockItem> WHOLE_FISH = blockItem(ModBlocks.WHOLE_FISH);
	public static final RegistryObject<BlockItem> POON_CHOI = blockItem(ModBlocks.POON_CHOI);
	public static final RegistryObject<BlockItem> RICE_CAKE = blockItem(ModBlocks.RICE_CAKE);
	public static final RegistryObject<BlockItem> KITCHEN_GOD_ALTAR = blockItem(ModBlocks.KITCHEN_GOD_ALTAR);
	public static final RegistryObject<BlockItem> CAISHEN_STATUE = blockItem(ModBlocks.CAISHEN_STATUE);
	public static final RegistryObject<BlockItem> GUZHENG_STAND = blockItem(ModBlocks.GUZHENG_STAND);
	public static final RegistryObject<BlockItem> FESTIVAL_LANTERN = blockItem(ModBlocks.FESTIVAL_LANTERN);
	public static final RegistryObject<BlockItem> MEDIUM_RED_LANTERN = lanternItem(ModBlocks.MEDIUM_RED_LANTERN);
	public static final RegistryObject<BlockItem> LARGE_RED_LANTERN = lanternItem(ModBlocks.LARGE_RED_LANTERN);
	public static final RegistryObject<BlockItem> MEDIUM_FESTIVAL_LANTERN = lanternItem(ModBlocks.MEDIUM_FESTIVAL_LANTERN);
	public static final RegistryObject<BlockItem> LARGE_FESTIVAL_LANTERN = lanternItem(ModBlocks.LARGE_FESTIVAL_LANTERN);

	private static RegistryObject<BlockItem> blockItem(RegistryObject<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
	}

	private static RegistryObject<Item> dish(String name, int nutrition, float saturation) {
		return dish(name, nutrition, saturation, null);
	}

	private static RegistryObject<Item> dish(String name, int nutrition, float saturation, @Nullable Item container) {
		return ITEMS.register(name, () -> {
			var food = new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).alwaysEat();
			var properties = new Item.Properties().stacksTo(16);
			return new ReunionFoodItem(properties.food(food.build()), container);
		});
	}

	private static RegistryObject<BlockItem> lanternItem(RegistryObject<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new ClusterLantern.Placement(block.get(), new Item.Properties()));
	}

	private static RegistryObject<BlockItem> paperItem(RegistryObject<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new PaperItem(block.get(), new Item.Properties()));
	}

	private static RegistryObject<FirecrackerItem> registerFirecrackerBlockItem(RegistryObject<FirecrackerBlock> block) {
		return ITEMS.register(block.getId().getPath(), () -> new FirecrackerItem(block.get(), new Item.Properties()));
	}

	private static RegistryObject<BlockItem> registerFirecrackerPropItem(RegistryObject<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new FirecrackerPropItem(block.get(), new Item.Properties()));
	}
}
