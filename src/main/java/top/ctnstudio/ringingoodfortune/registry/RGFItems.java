package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.firework.LongFireworkTubeItem;
import top.ctnstudio.ringingoodfortune.common.decoration.ClusterLantern;
import top.ctnstudio.ringingoodfortune.common.decoration.IncenseItem;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.item.festival.FestivalGuideItem;
import top.ctnstudio.ringingoodfortune.common.item.firecracker.*;

public final class RGFItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RingInGoodFortune.MOD_ID);

	public static final DeferredItem<FirecrackerItem> FIRECRACKER_NORMAL = registerFirecrackerBlockItem(RGFBlocks.FIRECRACKER_NORMAL);
	public static final DeferredItem<FirecrackerItem> FIRECRACKER_MATCH = registerFirecrackerBlockItem(RGFBlocks.FIRECRACKER_MATCH);
	public static final DeferredItem<BlockItem> FIRECRACKER_TWO_STAGE = registerFirecrackerPropItem(RGFBlocks.FIRECRACKER_TWO_STAGE);
	public static final DeferredItem<SnapCrackerItem> FIRECRACKER_SNAP =
			ITEMS.register("firecracker_snap", () -> new SnapCrackerItem(new Item.Properties()));
	public static final DeferredItem<SparklerItem> FIREWORK_SPARKLER =
			ITEMS.register("firework_sparkler", () -> new SparklerItem(new Item.Properties()));
	public static final DeferredItem<BlockItem> FIREWORK_TUBE_NORMAL = registerFirecrackerPropItem(RGFBlocks.FIREWORK_TUBE_NORMAL);
	public static final DeferredItem<BlockItem> FIREWORK_TUBE_LARGE = registerFirecrackerPropItem(RGFBlocks.FIREWORK_TUBE_LARGE);
	public static final DeferredItem<IronBasinItem> IRON_BASIN = ITEMS.register(
			"iron_basin", () -> new IronBasinItem(new Item.Properties()));
	public static final DeferredItem<LighterItem> LIGHTER = ITEMS.register(
			"lighter",
			() -> new LighterItem(new Item.Properties()));
	public static final DeferredItem<BlockItem> FIRECRACKER_CHAIN = registerFirecrackerPropItem(RGFBlocks.FIRECRACKER_CHAIN);
	public static final DeferredItem<BlockItem> FUSE = ITEMS.registerSimpleBlockItem(RGFBlocks.FUSE);
	public static final DeferredItem<BlockItem> FAST_FUSE = ITEMS.registerSimpleBlockItem(RGFBlocks.FAST_FUSE);
	public static final DeferredItem<BlockItem> STRONG_FUSE = ITEMS.registerSimpleBlockItem(RGFBlocks.STRONG_FUSE);

	public static final DeferredItem<FestivalGuideItem> FESTIVAL_GUIDE =
			ITEMS.register("festival_guide", () -> new FestivalGuideItem(new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> LABA_PORRIDGE = ITEMS.register("laba_porridge", () -> new Item(
			new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
					.nutrition(6).saturationModifier(0.6F).alwaysEdible().usingConvertsTo(Items.BOWL).build())));
	public static final DeferredItem<Item> LABA_GARLIC = ITEMS.register("laba_garlic", () -> new Item(
			new Item.Properties().stacksTo(16).food(new FoodProperties.Builder()
					.nutrition(3).saturationModifier(0.3F).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())));
	public static final DeferredItem<Item> KITCHEN_GOD_CANDY =
			ITEMS.register("kitchen_god_candy", () -> new Item(new Item.Properties()));

	public static final DeferredItem<Item> FIRECRACKER_LARGE = ITEMS.registerSimpleItem("firecracker_large");
	public static final DeferredItem<Item> BROOM = ITEMS.registerSimpleItem("broom", new Item.Properties().stacksTo(1));
	public static final DeferredItem<Item> RED_PAPER = ITEMS.registerSimpleItem("red_paper");
	public static final DeferredItem<Item> WRITING_BRUSH = ITEMS.registerSimpleItem("writing_brush");
	public static final DeferredItem<Item> GUZHENG = ITEMS.registerSimpleItem("guzheng");
	public static final DeferredItem<Item> SHEET_MUSIC = ITEMS.registerSimpleItem("sheet_music");
	public static final DeferredItem<Item> DUMPLING = ITEMS.registerSimpleItem("dumpling");
	public static final DeferredItem<Item> CANDY = ITEMS.registerSimpleItem("candy");
	public static final DeferredItem<Item> RED_DATE = ITEMS.registerSimpleItem("red_date");
	public static final DeferredItem<Item> TANGYUAN = ITEMS.registerSimpleItem("tangyuan");
	public static final DeferredItem<Item> YUANXIAO = ITEMS.registerSimpleItem("yuanxiao");
	public static final DeferredItem<Item> RED_ENVELOPE = ITEMS.registerSimpleItem("red_envelope");
	public static final DeferredItem<Item> COPPER_COIN = ITEMS.registerSimpleItem("copper_coin");
	public static final DeferredItem<Item> GOLD_INGOT_SYCEE = ITEMS.registerSimpleItem("gold_ingot_sycee");
	public static final DeferredItem<Item> LUCKY_MONEY = ITEMS.registerSimpleItem("lucky_money");
	public static final DeferredItem<Item> LION_DANCE_TOKEN = ITEMS.registerSimpleItem("lion_dance_token");
	public static final DeferredItem<Item> GRANDMAS_PICKLED_GREENS = ITEMS.registerSimpleItem("grandmas_pickled_greens");
	public static final DeferredItem<Item> BEIJING_SAUCE_PORK = ITEMS.registerSimpleItem("beijing_sauce_pork");
	public static final DeferredItem<Item> PINE_NUT_CORN = ITEMS.registerSimpleItem("pine_nut_corn");
	public static final DeferredItem<Item> GINGER_COLA = ITEMS.registerSimpleItem("ginger_cola");
	public static final DeferredItem<Item> BRAISED_LIONS_HEAD = ITEMS.registerSimpleItem("braised_lions_head");
	public static final DeferredItem<Item> CANDIED_SWEET_POTATO = ITEMS.registerSimpleItem("candied_sweet_potato");
	public static final DeferredItem<Item> LANGFANG_PORK_GARLIC_SCAPES =
			ITEMS.registerSimpleItem("langfang_pork_garlic_scapes");
	public static final DeferredItem<Item> BAODING_BRAISED_CHICKEN = ITEMS.registerSimpleItem("baoding_braised_chicken");
	public static final DeferredItem<Item> CRISPY_PORK = ITEMS.registerSimpleItem("crispy_pork");
	public static final DeferredItem<Item> JIANFU_PORK = ITEMS.registerSimpleItem("jianfu_pork");
	public static final DeferredItem<Item> ROAST_CHICKEN = ITEMS.registerSimpleItem("roast_chicken");

	public static final DeferredItem<BlockItem> FIREWORK_RACK = ITEMS.registerSimpleBlockItem(RGFBlocks.FIREWORK_RACK);
	public static final DeferredItem<BlockItem> FIREWORK_WORKBENCH = ITEMS.registerSimpleBlockItem(RGFBlocks.FIREWORK_WORKBENCH);
	public static final DeferredItem<LongFireworkTubeItem> FIREWORK_TUBE_LONG =
			ITEMS.register("firework_tube_long", () -> new LongFireworkTubeItem(new Item.Properties()));
	public static final DeferredItem<BlockItem> FIRECRACKER_BIG_RED = ITEMS.registerSimpleBlockItem(RGFBlocks.FIRECRACKER_BIG_RED);
	public static final DeferredItem<BlockItem> RED_LANTERN = ITEMS.registerSimpleBlockItem(RGFBlocks.RED_LANTERN);
	public static final DeferredItem<BlockItem> INCENSE_BURNER = ITEMS.registerSimpleBlockItem(RGFBlocks.INCENSE_BURNER);
	public static final DeferredItem<IncenseItem> INCENSE = ITEMS.register(
			RGFBlocks.INCENSE.getId().getPath(), () -> new IncenseItem(RGFBlocks.INCENSE.get(),
					new Item.Properties()));
	public static final DeferredItem<BlockItem> PAPER_CUT = ITEMS.registerSimpleBlockItem(RGFBlocks.PAPER_CUT);
	public static final DeferredItem<BlockItem> VERTICAL_COUPLET = paperItem(RGFBlocks.VERTICAL_COUPLET);
	public static final DeferredItem<BlockItem> COUPLET_BANNER = paperItem(RGFBlocks.COUPLET_BANNER);
	public static final DeferredItem<BlockItem> FU = paperItem(RGFBlocks.FU);
	public static final DeferredItem<BlockItem> DIAMOND_PAINTING = paperItem(RGFBlocks.DIAMOND_PAINTING);
	public static final DeferredItem<BlockItem> QIN_QIONG_PRINT = paperItem(RGFBlocks.QIN_QIONG_PRINT);
	public static final DeferredItem<BlockItem> YUCHI_GONG_PRINT = paperItem(RGFBlocks.YUCHI_GONG_PRINT);
	public static final DeferredItem<BlockItem> ZHONG_KUI_PRINT = ITEMS.registerSimpleBlockItem(RGFBlocks.ZHONG_KUI_PRINT);
	public static final DeferredItem<BlockItem> CAISHEN_PRINT = ITEMS.registerSimpleBlockItem(RGFBlocks.CAISHEN_PRINT);
	public static final DeferredItem<BlockItem> WHOLE_FISH = ITEMS.registerSimpleBlockItem(RGFBlocks.WHOLE_FISH);
	public static final DeferredItem<BlockItem> POON_CHOI = ITEMS.registerSimpleBlockItem(RGFBlocks.POON_CHOI);
	public static final DeferredItem<BlockItem> RICE_CAKE = ITEMS.registerSimpleBlockItem(RGFBlocks.RICE_CAKE);
	public static final DeferredItem<BlockItem> KITCHEN_GOD_ALTAR = ITEMS.registerSimpleBlockItem(RGFBlocks.KITCHEN_GOD_ALTAR);
	public static final DeferredItem<BlockItem> CAISHEN_STATUE = ITEMS.registerSimpleBlockItem(RGFBlocks.CAISHEN_STATUE);
	public static final DeferredItem<BlockItem> GUZHENG_STAND = ITEMS.registerSimpleBlockItem(RGFBlocks.GUZHENG_STAND);
	public static final DeferredItem<BlockItem> FESTIVAL_LANTERN = ITEMS.registerSimpleBlockItem(RGFBlocks.FESTIVAL_LANTERN);
	public static final DeferredItem<BlockItem> MEDIUM_RED_LANTERN = lanternItem(RGFBlocks.MEDIUM_RED_LANTERN);
	public static final DeferredItem<BlockItem> LARGE_RED_LANTERN = lanternItem(RGFBlocks.LARGE_RED_LANTERN);
	public static final DeferredItem<BlockItem> MEDIUM_FESTIVAL_LANTERN = lanternItem(RGFBlocks.MEDIUM_FESTIVAL_LANTERN);
	public static final DeferredItem<BlockItem> LARGE_FESTIVAL_LANTERN = lanternItem(RGFBlocks.LARGE_FESTIVAL_LANTERN);

	private static DeferredItem<BlockItem> lanternItem(DeferredBlock<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new ClusterLantern.Placement(block.get(), new Item.Properties()));
	}

	private static DeferredItem<BlockItem> paperItem(DeferredBlock<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new PaperItem(block.get(), new Item.Properties()));
	}

	private static DeferredItem<FirecrackerItem> registerFirecrackerBlockItem(DeferredBlock<FirecrackerBlock> block) {
		return ITEMS.register(block.getId().getPath(), () -> new FirecrackerItem(block.get(), new Item.Properties()));
	}

	private static DeferredItem<BlockItem> registerFirecrackerPropItem(DeferredBlock<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), () -> new FirecrackerPropItem(block.get(), new Item.Properties()));
	}
}
