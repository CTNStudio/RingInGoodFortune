package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class ZhCnLanguageProvider extends LanguageProvider {
    public ZhCnLanguageProvider(PackOutput output) {
        super(output, RingInGoodFortune.MOD_ID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        add(ModBlocks.FIRECRACKER.get(), "小鞭炮");
        add(ModBlocks.WATER_FIRECRACKER.get(), "水雷鞭炮");
        add(ModBlocks.MATCH_CRACKER.get(), "擦炮");
        add(ModBlocks.TWO_STAGE_FIRECRACKER.get(), "二踢脚");
        add(FirecrackerWaterproof.COATED_TOOLTIP, "已上蜡");
        add(FirecrackerWaterproof.FLOATING_TOOLTIP, "可浮在水面");
        add(FirecrackerWaterproof.COATING_HINT, "可上蜡");
        add("jei.ring_in_good_fortune.world_waxing", "世界交互：上蜡 / 去蜡");
        add("jei.ring_in_good_fortune.world_waxing.wax_hint", "手持蜜脾右键已放置的实体");
        add("jei.ring_in_good_fortune.world_waxing.unwax_hint", "手持任意斧头右键已放置的实体");
        add(ModBlocks.FESTIVAL_FIREWORK.get(), "春节烟花");
        add(ModBlocks.BIG_FIREWORK.get(), "大烟花");
        add(ModItems.IRON_BASIN.get(), "铁盆");
        add(ModBlocks.LIGHTER.get(), "打火机");
        add(ModBlocks.FIRECRACKER_STRING.get(), "挂鞭");
        add(ModBlocks.EXPLOSIVE_BAMBOO.get(), "爆竹");
        add(ModBlocks.FUSE.get(), "引线");
        add(ModBlocks.FAST_FUSE.get(), "快速引线");
        add(ModBlocks.STRONG_FUSE.get(), "强力引线");
        add(ModItems.SNAP_CRACKER.get(), "摔炮");
        add(ModItems.SPARKLER.get(), "仙女棒");
        add(ModItems.FESTIVAL_GUIDE.get(), "年俗指南");
        add(ModItems.LABA_PORRIDGE.get(), "腊八粥");
        add(ModItems.LABA_GARLIC.get(), "腊八蒜");
        add(ModItems.KITCHEN_GOD_CANDY.get(), "糖瓜");
        add("item.ring_in_good_fortune.festival_guide.prepare", "腊月备年 · 制作并品尝腊八粥或腊八蒜。");
        add("item.ring_in_good_fortune.festival_guide.offer", "腊月祭灶 · 持糖瓜右键烟熏炉，向灶王献上供品。");
        add("item.ring_in_good_fortune.festival_guide.decorate", "除夕守岁 · 祭灶赐福已完成，可以开始布新。");
        add("message.ring_in_good_fortune.offering.prepare_first", "先制作并品尝腊八粥或腊八蒜，再来祭灶。");
        add("message.ring_in_good_fortune.offering.already_blessed", "你已经获得灶王赐福。");
        add("message.ring_in_good_fortune.offering.blessed", "灶王收下了糖瓜，为你赐福。布新阶段已解锁。");
        add(ModEntityTypes.THROWN_FIRECRACKER.get(), "小鞭炮");
        add(ModEntityTypes.THROWN_SNAP_CRACKER.get(), "摔炮");
        add(ModEntityTypes.FESTIVAL_FIREWORK.get(), "春节烟花");
        add(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), "二踢脚");
        add(ModEntityTypes.FIRECRACKER_STRING.get(), "挂鞭");
        add(ModEntityTypes.EXPLOSIVE_BAMBOO.get(), "爆竹");
        add(ModEntityTypes.RIDEABLE_FIREWORK.get(), "大烟花");
        add(ModEntityTypes.FLYING_BASIN.get(), "铁盆");
        add(ModEntityTypes.PHYSICS_ITEM.get(), "物理物品");
        add(ModEntityTypes.NIAN_BEAST.get(), "狮龙·惊年醒春");
        add(ModEntityTypes.CAISHEN.get(), "财神");
        add(ModEntityTypes.FESTIVAL_CHILD.get(), "节日小孩");
        ModItems.PLANNED_ITEMS.forEach(item -> add(item.item(), item.chineseName()));
        add(FlyingBasinEntity.BUCKET_NAME_KEY, "铁桶");
        add(ModAdvancementProvider.titleKey("root"), "年声送福");
        add(ModAdvancementProvider.descriptionKey("root"), "获得节庆烟火、腊八粥或腊八蒜");
        add(ModAdvancementProvider.titleKey("laba_prep"), "腊月备年");
        add(ModAdvancementProvider.descriptionKey("laba_prep"), "制作并品尝腊八粥或腊八蒜");
        add(ModAdvancementProvider.titleKey("kitchen_god_blessing"), "祭灶赐福");
        add(ModAdvancementProvider.descriptionKey("kitchen_god_blessing"), "持糖瓜右键烟熏炉，向灶王献上供品");
        add(ModAdvancementProvider.titleKey("snap_pop"), "一摔即响");
        add(ModAdvancementProvider.descriptionKey("snap_pop"), "丢出一颗摔炮并让它清脆炸响");
        add(ModAdvancementProvider.titleKey("sparkler_night"), "星火点岁");
        add(ModAdvancementProvider.descriptionKey("sparkler_night"), "在手中点燃一根仙女棒");
        add(ModAdvancementProvider.titleKey("bow_shot"), "穿杨送福");
        add(ModAdvancementProvider.descriptionKey("bow_shot"), "用弓把副手中的鞭炮或摔炮发射出去");
        add(ModAdvancementProvider.titleKey("blast_fishing"), "年年有鱼");
        add(ModAdvancementProvider.descriptionKey("blast_fishing"), "在水下用鞭炮震飞游鱼");
        add(ModAdvancementProvider.titleKey("chest_prank"), "开箱大吉");
        add(ModAdvancementProvider.descriptionKey("chest_prank"), "在容器里引爆一根点燃的鞭炮");
        add(ModAdvancementProvider.titleKey("sky_rider"), "一飞冲天");
        add(ModAdvancementProvider.descriptionKey("sky_rider"), "骑乘大烟花一路升空直到顶点绽放");
        add(ModAdvancementProvider.titleKey("basin_head"), "盆从天降");
        add(ModAdvancementProvider.descriptionKey("basin_head"), "让炸飞的铁盆或铁桶精准扣在玩家脑袋上");
        add(ModCreativeModeTabs.TITLE_KEY, "年声送福");
        add(ModCreativeModeTabs.FESTIVITIES_TITLE_KEY, "节庆用品");
        add(ModCreativeModeTabs.FIRECRACKERS_TITLE_KEY, "鞭炮");
        add(CreativeTabLayout.ALL_TITLE_KEY, "全部");
        add(CreativeTabLayout.OTHER_TITLE_KEY, "其他");
        add(CreativeTabLayout.SELECT_CATEGORY_KEY, "选择分类");
        add("creative.ring_in_good_fortune.filter.firecrackers", "鞭炮");
        add("creative.ring_in_good_fortune.filter.fireworks", "烟花");
        add("creative.ring_in_good_fortune.filter.waxable", "可上蜡");
        add("creative.ring_in_good_fortune.filter.unwaxable", "可去蜡");
        add("creative.ring_in_good_fortune.filter.firecrackers.short", "鞭");
        add("creative.ring_in_good_fortune.filter.fireworks.short", "烟");
        add("creative.ring_in_good_fortune.filter.waxable.short", "蜡");
        add("creative.ring_in_good_fortune.filter.unwaxable.short", "除");
        add("creative.ring_in_good_fortune.filter.previous_page", "上一组筛选");
        add("creative.ring_in_good_fortune.filter.next_page", "下一组筛选");
        add("creative.ring_in_good_fortune.filter.previous_items", "上一页物品");
        add("creative.ring_in_good_fortune.filter.next_items", "下一页物品");
    }
}
