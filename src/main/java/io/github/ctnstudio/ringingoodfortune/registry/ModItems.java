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
import java.util.List;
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
    public static final DeferredItem<BlockItem> FUSE = registerPlainBlockItem(ModBlocks.FUSE);
    public static final DeferredItem<BlockItem> FAST_FUSE = registerPlainBlockItem(ModBlocks.FAST_FUSE);
    public static final DeferredItem<BlockItem> STRONG_FUSE = registerPlainBlockItem(ModBlocks.STRONG_FUSE);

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

    public static final List<PlannedItem> PLANNED_ITEMS = List.of(
            planned("red_paper", "红纸", "Red Paper", true),
            planned("writing_brush", "毛笔", "Writing Brush", true),
            planned("guzheng", "古筝", "Guzheng", false),
            planned("sheet_music", "乐谱", "Sheet Music", true),
            planned("dumpling", "饺子", "Dumpling", false),
            planned("candy", "糖果", "Candy", false),
            planned("red_date", "红枣", "Red Date", false),
            planned("tangyuan", "汤圆", "Tangyuan", false),
            planned("yuanxiao", "元宵", "Yuanxiao", false),
            planned("red_envelope", "拜年红包", "New Year Red Envelope", false),
            planned("copper_coin", "铜钱", "Copper Coin", false),
            planned("gold_ingot_sycee", "金元宝", "Gold Sycee", false),
            planned("lucky_money", "小孩压岁钱", "Lucky Money", false),
            planned("lion_dance_token", "醒狮印记", "Lion Dance Token", false),
            planned("grandmas_pickled_greens", "外婆菜", "Grandma's Pickled Greens", false),
            planned("beijing_sauce_pork", "京酱肉丝", "Beijing-Style Shredded Pork", false),
            planned("pine_nut_corn", "松仁玉米", "Corn with Pine Nuts", false),
            planned("ginger_cola", "姜丝可乐", "Ginger Cola", false),
            planned("braised_lions_head", "红烧狮子头（四喜丸子）", "Braised Lion's Head Meatballs", false),
            planned("candied_sweet_potato", "拔丝地瓜", "Candied Sweet Potatoes", false),
            planned("langfang_pork_garlic_scapes", "廊坊肉炒蒜苔", "Langfang Pork with Garlic Scapes", false),
            planned("baoding_braised_chicken", "保定家常扒鸡", "Baoding Braised Chicken", false),
            planned("crispy_pork", "小酥肉", "Crispy Pork", false),
            planned("jianfu_pork", "健腐肉", "Jianfu Pork", false),
            planned("roast_chicken", "烧鸡", "Roast Chicken", true),
            planned(ModBlocks.BIG_RED_CRACKER, "大地红", "Big Red Firecrackers", false),
            planned(ModBlocks.RED_LANTERN, "红灯笼", "Red Lantern", true),
            planned(ModBlocks.PAPER_CUT, "窗花", "Paper Window Cutout", false),
            planned(ModBlocks.COUPLET_UPPER, "上联", "Upper Spring Couplet", false),
            planned(ModBlocks.COUPLET_LOWER, "下联", "Lower Spring Couplet", false),
            planned(ModBlocks.COUPLET_BANNER, "横批", "Spring Couplet Banner", false),
            planned(ModBlocks.FU, "正福", "Upright Fu", false),
            planned(ModBlocks.INVERTED_FU, "倒福", "Inverted Fu", false),
            planned(ModBlocks.QIN_QIONG_PRINT, "秦琼门画", "Qin Qiong Door Print", false),
            planned(ModBlocks.YUCHI_GONG_PRINT, "尉迟恭门画", "Yuchi Gong Door Print", false),
            planned(ModBlocks.ZHONG_KUI_PRINT, "钟馗门画", "Zhong Kui Door Print", false),
            planned(ModBlocks.CAISHEN_PRINT, "财神门画", "Caishen Door Print", false),
            planned(ModBlocks.WHOLE_FISH, "整鱼", "Whole Fish", false),
            planned(ModBlocks.POON_CHOI, "盆菜", "Poon Choi", false),
            planned(ModBlocks.RICE_CAKE, "年糕", "Rice Cake", false),
            planned(ModBlocks.KITCHEN_GOD_ALTAR, "祭灶台", "Kitchen God Altar", false),
            planned(ModBlocks.CAISHEN_STATUE, "财神像", "Caishen Statue", false),
            planned(ModBlocks.GUZHENG_STAND, "琴架", "Guzheng Stand", false),
            planned(ModBlocks.FESTIVAL_LANTERN, "花灯", "Festival Lantern", false));

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private static DeferredItem<FirecrackerItem> registerFirecrackerBlockItem(DeferredBlock<FirecrackerBlock> block) {
        return ITEMS.register(block.getId().getPath(), () -> new FirecrackerItem(block.get(), new Item.Properties()));
    }

    private static DeferredItem<BlockItem> registerFirecrackerPropItem(DeferredBlock<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new FirecrackerPropItem(block.get(), new Item.Properties()));
    }

    private static DeferredItem<BlockItem> registerPlainBlockItem(DeferredBlock<? extends Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static PlannedItem planned(String name, String chineseName, String englishName, boolean hasTexture) {
        return new PlannedItem(ITEMS.register(name, () -> new Item(new Item.Properties())),
                chineseName, englishName, hasTexture);
    }

    private static PlannedItem planned(DeferredBlock<Block> block, String chineseName, String englishName,
                                       boolean hasTexture) {
        return new PlannedItem(registerPlainBlockItem(block), chineseName, englishName, hasTexture);
    }

    public static final class PlannedItem {
        private final DeferredItem<? extends Item> holder;
        private final String chineseName;
        private final String englishName;
        private final boolean hasTexture;

        private PlannedItem(DeferredItem<? extends Item> holder, String chineseName, String englishName,
                            boolean hasTexture) {
            this.holder = holder;
            this.chineseName = chineseName;
            this.englishName = englishName;
            this.hasTexture = hasTexture;
        }

        public Item item() {
            return holder.get();
        }

        public String chineseName() {
            return chineseName;
        }

        public String englishName() {
            return englishName;
        }

        public boolean hasTexture() {
            return hasTexture;
        }
    }
}
