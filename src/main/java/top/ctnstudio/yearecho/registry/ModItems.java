package top.ctnstudio.yearecho.registry;

import top.ctnstudio.yearecho.common.gameplay.granular.GrainTool;
import top.ctnstudio.yearecho.common.firework.LongFireworkTubeItem;
import top.ctnstudio.yearecho.common.decoration.ClusterLantern;
import top.ctnstudio.yearecho.common.decoration.IncenseItem;
import top.ctnstudio.yearecho.common.decoration.PaperItem;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.yearecho.common.item.festival.FestivalGuideItem;
import top.ctnstudio.yearecho.common.item.festival.SkyMonkeyItem;
import top.ctnstudio.yearecho.common.item.festival.RedEnvelopeItem;
import top.ctnstudio.yearecho.common.item.festival.FestivalPerformanceItem;
import top.ctnstudio.yearecho.common.item.festival.LanternRiddleItem;
import top.ctnstudio.yearecho.common.item.festival.ReunionFoodItem;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.component.Consumables;
import top.ctnstudio.yearecho.common.item.firecracker.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(YearEcho.MOD_ID);

	public static final DeferredItem<FirecrackerItem> FIRECRACKER_NORMAL = registerFirecrackerBlockItem(ModBlocks.FIRECRACKER_NORMAL);
	public static final DeferredItem<FirecrackerItem> FIRECRACKER_MATCH = registerFirecrackerBlockItem(ModBlocks.FIRECRACKER_MATCH);
	public static final DeferredItem<BlockItem> FIRECRACKER_TWO_STAGE = registerFirecrackerPropItem(ModBlocks.FIRECRACKER_TWO_STAGE);
	public static final DeferredItem<SnapCrackerItem> FIRECRACKER_SNAP =
			ITEMS.register("firecracker_snap", id -> new SnapCrackerItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<SparklerItem> FIREWORK_SPARKLER =
			ITEMS.register("firework_sparkler", id -> new SparklerItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<BlockItem> FIREWORK_TUBE_NORMAL = registerFirecrackerPropItem(ModBlocks.FIREWORK_TUBE_NORMAL);
	public static final DeferredItem<BlockItem> FIREWORK_TUBE_LARGE = registerFirecrackerPropItem(ModBlocks.FIREWORK_TUBE_LARGE);
	public static final DeferredItem<IronBasinItem> IRON_BASIN = ITEMS.register(
			"iron_basin", id -> new IronBasinItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<LighterItem> LIGHTER = ITEMS.register(
			"lighter",
			id -> new LighterItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<BlockItem> FIRECRACKER_CHAIN = registerFirecrackerPropItem(ModBlocks.FIRECRACKER_CHAIN);
	public static final DeferredItem<BlockItem> GREEN_FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.GREEN_FUSE);
	public static final DeferredItem<BlockItem> YELLOW_FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.YELLOW_FUSE);
	public static final DeferredItem<BlockItem> RED_FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.RED_FUSE);
	public static final DeferredItem<BlockItem> WHITE_FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.WHITE_FUSE);

	public static final DeferredItem<FestivalGuideItem> FESTIVAL_GUIDE =
			ITEMS.register("festival_guide", id -> new FestivalGuideItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)));
	public static final DeferredItem<Item> LABA_PORRIDGE = ITEMS.register("laba_porridge", id -> new Item(
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(16).food(new FoodProperties.Builder()
					.nutrition(6).saturationModifier(0.6F).alwaysEdible().build()).usingConvertsTo(Items.BOWL)));
	public static final DeferredItem<Item> LABA_GARLIC = ITEMS.register("laba_garlic", id -> new Item(
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(16).food(new FoodProperties.Builder()
					.nutrition(3).saturationModifier(0.3F).alwaysEdible().build()).usingConvertsTo(Items.GLASS_BOTTLE)));
	public static final DeferredItem<Item> KITCHEN_GOD_CANDY =
			ITEMS.register("kitchen_god_candy", id -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));

	public static final DeferredItem<Item> FIRECRACKER_LARGE = ITEMS.registerSimpleItem("firecracker_large");
	public static final DeferredItem<SkyMonkeyItem> SKY_MONKEY =
			ITEMS.register("sky_monkey", id -> new SkyMonkeyItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<GrainTool> BROOM = ITEMS.registerItem("broom", GrainTool::new, properties -> properties.stacksTo(1));
	public static final DeferredItem<GrainTool> GRAIN_SHOVEL = ITEMS.registerItem("grain_shovel", GrainTool::new, properties -> properties.stacksTo(1));
	public static final DeferredItem<GrainTool> DUSTPAN = ITEMS.registerItem("dustpan", GrainTool::new, properties -> properties.stacksTo(1));
	public static final DeferredItem<BlockItem> TRASH_BIN = ITEMS.registerSimpleBlockItem(ModBlocks.TRASH_BIN);
	public static final DeferredItem<Item> RED_PAPER = ITEMS.registerSimpleItem("red_paper");
	public static final DeferredItem<Item> WRITING_BRUSH = ITEMS.registerSimpleItem("writing_brush");
	public static final DeferredItem<Item> GUZHENG = ITEMS.registerSimpleItem("guzheng");
	public static final DeferredItem<Item> SHEET_MUSIC = ITEMS.registerSimpleItem("sheet_music");
	public static final DeferredItem<Item> DUMPLING = dish("dumpling", 5, 0.6F);
	public static final DeferredItem<Item> CANDY = dish("candy", 1, 0.1F);
	public static final DeferredItem<Item> RED_DATE = dish("red_date", 2, 0.3F);
	public static final DeferredItem<Item> TANGYUAN = dish("tangyuan", 6, 0.6F, Items.BOWL);
	public static final DeferredItem<Item> YUANXIAO = dish("yuanxiao", 6, 0.6F);
	public static final DeferredItem<Item> LANTERN_RIDDLE = ITEMS.register("lantern_riddle",
			id -> new LanternRiddleItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)));
	public static final DeferredItem<Item> IRON_FLOWER = ITEMS.register("iron_flower",
			id -> new FestivalPerformanceItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)));
	public static final DeferredItem<Item> DRAGON_DANCE = ITEMS.register("dragon_dance",
			id -> new FestivalPerformanceItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)));
	public static final DeferredItem<Item> LION_DANCE = ITEMS.register("lion_dance",
			id -> new FestivalPerformanceItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)));
	public static final DeferredItem<Item> RED_ENVELOPE = ITEMS.register("red_envelope", id -> new RedEnvelopeItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<Item> COPPER_COIN = ITEMS.registerSimpleItem("copper_coin");
	public static final DeferredItem<Item> GOLD_INGOT_SYCEE = ITEMS.registerSimpleItem("gold_ingot_sycee");
	public static final DeferredItem<Item> LUCKY_MONEY = ITEMS.register("lucky_money", id -> new RedEnvelopeItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<Item> LION_DANCE_TOKEN = ITEMS.registerSimpleItem("lion_dance_token");
	public static final DeferredItem<Item> GRANDMAS_PICKLED_GREENS = dish("grandmas_pickled_greens", 4, 0.5F, Items.BOWL);
	public static final DeferredItem<Item> BEIJING_SAUCE_PORK = dish("beijing_sauce_pork", 7, 0.8F);
	public static final DeferredItem<Item> PINE_NUT_CORN = dish("pine_nut_corn", 5, 0.5F);
	public static final DeferredItem<Item> GINGER_COLA = dish("ginger_cola", 3, 0.3F, Items.GLASS_BOTTLE);
	public static final DeferredItem<Item> BRAISED_LIONS_HEAD = dish("braised_lions_head", 8, 0.8F);
	public static final DeferredItem<Item> CANDIED_SWEET_POTATO = dish("candied_sweet_potato", 5, 0.5F);
	public static final DeferredItem<Item> LANGFANG_PORK_GARLIC_SCAPES = dish("langfang_pork_garlic_scapes", 7, 0.7F);
	public static final DeferredItem<Item> BAODING_BRAISED_CHICKEN = dish("baoding_braised_chicken", 8, 0.8F);
	public static final DeferredItem<Item> CRISPY_PORK = dish("crispy_pork", 6, 0.7F);
	public static final DeferredItem<Item> JIANFU_PORK = dish("jianfu_pork", 7, 0.8F);
	public static final DeferredItem<Item> ROAST_CHICKEN = dish("roast_chicken", 8, 0.8F);

	public static final DeferredItem<BlockItem> FIREWORK_RACK = ITEMS.registerSimpleBlockItem(ModBlocks.FIREWORK_RACK);
	public static final DeferredItem<BlockItem> FIREWORK_WORKBENCH = ITEMS.registerSimpleBlockItem(ModBlocks.FIREWORK_WORKBENCH);
	public static final DeferredItem<LongFireworkTubeItem> FIREWORK_TUBE_LONG =
			ITEMS.register("firework_tube_long", id -> new LongFireworkTubeItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
	public static final DeferredItem<BlockItem> FIRECRACKER_BIG_RED = ITEMS.registerSimpleBlockItem(ModBlocks.FIRECRACKER_BIG_RED);
	public static final DeferredItem<BlockItem> RED_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.RED_LANTERN);
	public static final DeferredItem<BlockItem> INCENSE_BURNER = ITEMS.registerSimpleBlockItem(ModBlocks.INCENSE_BURNER);
	public static final DeferredItem<IncenseItem> INCENSE = ITEMS.register(
			ModBlocks.INCENSE.getId().getPath(), id -> new IncenseItem(ModBlocks.INCENSE.get(),
					new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
	public static final DeferredItem<BlockItem> PAPER_CUT = ITEMS.registerSimpleBlockItem(ModBlocks.PAPER_CUT);
	public static final DeferredItem<BlockItem> VERTICAL_COUPLET = paperItem(ModBlocks.VERTICAL_COUPLET);
	public static final DeferredItem<BlockItem> COUPLET_BANNER = paperItem(ModBlocks.COUPLET_BANNER);
	public static final DeferredItem<BlockItem> FU = paperItem(ModBlocks.FU);
	public static final DeferredItem<BlockItem> DIAMOND_PAINTING = paperItem(ModBlocks.DIAMOND_PAINTING);
	public static final DeferredItem<BlockItem> QIN_QIONG_PRINT = paperItem(ModBlocks.QIN_QIONG_PRINT);
	public static final DeferredItem<BlockItem> YUCHI_GONG_PRINT = paperItem(ModBlocks.YUCHI_GONG_PRINT);
	public static final DeferredItem<BlockItem> ZHONG_KUI_PRINT = paperItem(ModBlocks.ZHONG_KUI_PRINT);
	public static final DeferredItem<BlockItem> CAISHEN_PRINT = paperItem(ModBlocks.CAISHEN_PRINT);
	public static final DeferredItem<BlockItem> WHOLE_FISH = ITEMS.registerSimpleBlockItem(ModBlocks.WHOLE_FISH);
	public static final DeferredItem<BlockItem> POON_CHOI = ITEMS.registerSimpleBlockItem(ModBlocks.POON_CHOI);
	public static final DeferredItem<BlockItem> RICE_CAKE = ITEMS.registerSimpleBlockItem(ModBlocks.RICE_CAKE);
	public static final DeferredItem<BlockItem> KITCHEN_GOD_ALTAR = ITEMS.registerSimpleBlockItem(ModBlocks.KITCHEN_GOD_ALTAR);
	public static final DeferredItem<BlockItem> CAISHEN_STATUE = ITEMS.registerSimpleBlockItem(ModBlocks.CAISHEN_STATUE);
	public static final DeferredItem<BlockItem> GUZHENG_STAND = ITEMS.registerSimpleBlockItem(ModBlocks.GUZHENG_STAND);
	public static final DeferredItem<BlockItem> FESTIVAL_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.FESTIVAL_LANTERN);
	public static final DeferredItem<BlockItem> MEDIUM_RED_LANTERN = lanternItem(ModBlocks.MEDIUM_RED_LANTERN);
	public static final DeferredItem<BlockItem> LARGE_RED_LANTERN = lanternItem(ModBlocks.LARGE_RED_LANTERN);
	public static final DeferredItem<BlockItem> MEDIUM_FESTIVAL_LANTERN = lanternItem(ModBlocks.MEDIUM_FESTIVAL_LANTERN);
	public static final DeferredItem<BlockItem> LARGE_FESTIVAL_LANTERN = lanternItem(ModBlocks.LARGE_FESTIVAL_LANTERN);

	private static DeferredItem<Item> dish(String name, int nutrition, float saturation) {
		return dish(name, nutrition, saturation, null);
	}

	private static DeferredItem<Item> dish(String name, int nutrition, float saturation, @Nullable Item container) {
		return ITEMS.register(name, id -> {
			var food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible();
			var properties = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(16);
			if (container != null) properties.usingConvertsTo(container);
			if (container == Items.GLASS_BOTTLE) properties.food(food.build(), Consumables.DEFAULT_DRINK);
			else properties.food(food.build());
			return new ReunionFoodItem(properties);
		});
	}

	private static DeferredItem<BlockItem> lanternItem(DeferredBlock<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), id -> new ClusterLantern.Placement(block.get(),
				new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
	}

	private static DeferredItem<BlockItem> paperItem(DeferredBlock<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), id -> new PaperItem(block.get(),
				new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
	}

	private static DeferredItem<FirecrackerItem> registerFirecrackerBlockItem(DeferredBlock<FirecrackerBlock> block) {
		return ITEMS.register(block.getId().getPath(), id -> new FirecrackerItem(block.get(),
				new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
	}

	private static DeferredItem<BlockItem> registerFirecrackerPropItem(DeferredBlock<? extends Block> block) {
		return ITEMS.register(block.getId().getPath(), id -> new FirecrackerPropItem(block.get(),
				new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
	}
}
