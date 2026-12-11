package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.item.festival.FestivalGuideItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerPropItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.IronBasinItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.LighterItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SnapCrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RingInGoodFortune.MOD_ID);

    public static final DeferredItem<FirecrackerItem> FIRECRACKER = registerFirecrackerBlockItem(ModBlocks.FIRECRACKER);
    public static final DeferredItem<FirecrackerItem> WATER_FIRECRACKER = registerFirecrackerBlockItem(ModBlocks.WATER_FIRECRACKER);
    public static final DeferredItem<FirecrackerItem> MATCH_CRACKER = registerFirecrackerBlockItem(ModBlocks.MATCH_CRACKER);
    public static final DeferredItem<BlockItem> TWO_STAGE_FIRECRACKER = registerFirecrackerPropItem(ModBlocks.TWO_STAGE_FIRECRACKER);
    public static final DeferredItem<SnapCrackerItem> SNAP_CRACKER =
            ITEMS.register("snap_cracker", () -> new SnapCrackerItem(new Item.Properties()));
    public static final DeferredItem<SparklerItem> SPARKLER =
            ITEMS.register("sparkler", () -> new SparklerItem(new Item.Properties()));
    public static final DeferredItem<BlockItem> FESTIVAL_FIREWORK = registerFirecrackerPropItem(ModBlocks.FESTIVAL_FIREWORK);
    public static final DeferredItem<BlockItem> BIG_FIREWORK = registerFirecrackerPropItem(ModBlocks.BIG_FIREWORK);
    public static final DeferredItem<IronBasinItem> IRON_BASIN = ITEMS.register(
            "iron_basin", () -> new IronBasinItem(new Item.Properties()));
    public static final DeferredItem<LighterItem> LIGHTER = ITEMS.register(
            ModBlocks.LIGHTER.getId().getPath(),
            () -> new LighterItem(ModBlocks.LIGHTER.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> FIRECRACKER_STRING = registerFirecrackerPropItem(ModBlocks.FIRECRACKER_STRING);
    public static final DeferredItem<BlockItem> EXPLOSIVE_BAMBOO = registerFirecrackerPropItem(ModBlocks.EXPLOSIVE_BAMBOO);
    public static final DeferredItem<BlockItem> FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.FUSE);
    public static final DeferredItem<BlockItem> FAST_FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.FAST_FUSE);
    public static final DeferredItem<BlockItem> STRONG_FUSE = ITEMS.registerSimpleBlockItem(ModBlocks.STRONG_FUSE);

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

    public static final DeferredItem<BlockItem> BIG_RED_CRACKER = ITEMS.registerSimpleBlockItem(ModBlocks.BIG_RED_CRACKER);
    public static final DeferredItem<BlockItem> RED_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.RED_LANTERN);
    public static final DeferredItem<BlockItem> PAPER_CUT = ITEMS.registerSimpleBlockItem(ModBlocks.PAPER_CUT);
    public static final DeferredItem<BlockItem> COUPLET_UPPER = ITEMS.registerSimpleBlockItem(ModBlocks.COUPLET_UPPER);
    public static final DeferredItem<BlockItem> COUPLET_LOWER = ITEMS.registerSimpleBlockItem(ModBlocks.COUPLET_LOWER);
    public static final DeferredItem<BlockItem> COUPLET_BANNER = ITEMS.registerSimpleBlockItem(ModBlocks.COUPLET_BANNER);
    public static final DeferredItem<BlockItem> FU = ITEMS.registerSimpleBlockItem(ModBlocks.FU);
    public static final DeferredItem<BlockItem> INVERTED_FU = ITEMS.registerSimpleBlockItem(ModBlocks.INVERTED_FU);
    public static final DeferredItem<BlockItem> QIN_QIONG_PRINT = ITEMS.registerSimpleBlockItem(ModBlocks.QIN_QIONG_PRINT);
    public static final DeferredItem<BlockItem> YUCHI_GONG_PRINT = ITEMS.registerSimpleBlockItem(ModBlocks.YUCHI_GONG_PRINT);
    public static final DeferredItem<BlockItem> ZHONG_KUI_PRINT = ITEMS.registerSimpleBlockItem(ModBlocks.ZHONG_KUI_PRINT);
    public static final DeferredItem<BlockItem> CAISHEN_PRINT = ITEMS.registerSimpleBlockItem(ModBlocks.CAISHEN_PRINT);
    public static final DeferredItem<BlockItem> WHOLE_FISH = ITEMS.registerSimpleBlockItem(ModBlocks.WHOLE_FISH);
    public static final DeferredItem<BlockItem> POON_CHOI = ITEMS.registerSimpleBlockItem(ModBlocks.POON_CHOI);
    public static final DeferredItem<BlockItem> RICE_CAKE = ITEMS.registerSimpleBlockItem(ModBlocks.RICE_CAKE);
    public static final DeferredItem<BlockItem> KITCHEN_GOD_ALTAR = ITEMS.registerSimpleBlockItem(ModBlocks.KITCHEN_GOD_ALTAR);
    public static final DeferredItem<BlockItem> CAISHEN_STATUE = ITEMS.registerSimpleBlockItem(ModBlocks.CAISHEN_STATUE);
    public static final DeferredItem<BlockItem> GUZHENG_STAND = ITEMS.registerSimpleBlockItem(ModBlocks.GUZHENG_STAND);
    public static final DeferredItem<BlockItem> FESTIVAL_LANTERN = ITEMS.registerSimpleBlockItem(ModBlocks.FESTIVAL_LANTERN);
	
    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private static DeferredItem<FirecrackerItem> registerFirecrackerBlockItem(DeferredBlock<FirecrackerBlock> block) {
        return ITEMS.register(block.getId().getPath(), () -> new FirecrackerItem(block.get(), new Item.Properties()));
    }

    private static DeferredItem<BlockItem> registerFirecrackerPropItem(DeferredBlock<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new FirecrackerPropItem(block.get(), new Item.Properties()));
    }
}
