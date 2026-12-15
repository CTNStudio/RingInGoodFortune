package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.firework.LongFireworkTubeItem;
import top.ctnstudio.ringingoodfortune.common.decoration.ClusterLantern;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.item.festival.FestivalFoodItem;
import top.ctnstudio.ringingoodfortune.common.item.festival.FestivalGuideItem;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.*;

public final class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RingInGoodFortune.MOD_ID);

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
	public static final RegistryObject<BlockItem> FUSE = blockItem(ModBlocks.FUSE);
	public static final RegistryObject<BlockItem> FAST_FUSE = blockItem(ModBlocks.FAST_FUSE);
	public static final RegistryObject<BlockItem> STRONG_FUSE = blockItem(ModBlocks.STRONG_FUSE);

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
	public static final RegistryObject<Item> BROOM = ITEMS.register("broom", () -> new Item(new Item.Properties().stacksTo(1)));
	public static final RegistryObject<Item> RED_PAPER = ITEMS.register("red_paper", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> WRITING_BRUSH = ITEMS.register("writing_brush", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GUZHENG = ITEMS.register("guzheng", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SHEET_MUSIC = ITEMS.register("sheet_music", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> DUMPLING = ITEMS.register("dumpling", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> CANDY = ITEMS.register("candy", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> RED_DATE = ITEMS.register("red_date", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> TANGYUAN = ITEMS.register("tangyuan", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> YUANXIAO = ITEMS.register("yuanxiao", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> RED_ENVELOPE = ITEMS.register("red_envelope", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> COPPER_COIN = ITEMS.register("copper_coin", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GOLD_INGOT_SYCEE = ITEMS.register("gold_ingot_sycee", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LUCKY_MONEY = ITEMS.register("lucky_money", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LION_DANCE_TOKEN = ITEMS.register("lion_dance_token", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GRANDMAS_PICKLED_GREENS = ITEMS.register("grandmas_pickled_greens", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> BEIJING_SAUCE_PORK = ITEMS.register("beijing_sauce_pork", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> PINE_NUT_CORN = ITEMS.register("pine_nut_corn", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GINGER_COLA = ITEMS.register("ginger_cola", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> BRAISED_LIONS_HEAD = ITEMS.register("braised_lions_head", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> CANDIED_SWEET_POTATO = ITEMS.register("candied_sweet_potato", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LANGFANG_PORK_GARLIC_SCAPES =
			ITEMS.register("langfang_pork_garlic_scapes", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> BAODING_BRAISED_CHICKEN = ITEMS.register("baoding_braised_chicken", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> CRISPY_PORK = ITEMS.register("crispy_pork", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> JIANFU_PORK = ITEMS.register("jianfu_pork", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> ROAST_CHICKEN = ITEMS.register("roast_chicken", () -> new Item(new Item.Properties()));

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
	public static final RegistryObject<BlockItem> ZHONG_KUI_PRINT = blockItem(ModBlocks.ZHONG_KUI_PRINT);
	public static final RegistryObject<BlockItem> CAISHEN_PRINT = blockItem(ModBlocks.CAISHEN_PRINT);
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
