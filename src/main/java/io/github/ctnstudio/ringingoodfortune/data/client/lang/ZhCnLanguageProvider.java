package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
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
        add(ModBlocks.FESTIVAL_FIREWORK.get(), "春节烟花");
        add(ModBlocks.BIG_FIREWORK.get(), "大烟花");
        add(ModItems.SNAP_CRACKER.get(), "摔炮");
        add(ModItems.SPARKLER.get(), "仙女棒");
        add(ModEntityTypes.THROWN_FIRECRACKER.get(), "小鞭炮");
        add(ModEntityTypes.THROWN_SNAP_CRACKER.get(), "摔炮");
        add(ModEntityTypes.FESTIVAL_FIREWORK.get(), "春节烟花");
        add(ModEntityTypes.RIDEABLE_FIREWORK.get(), "大烟花");
        add(ModCreativeModeTabs.TITLE_KEY, "年声送福");
        add(ModCreativeModeTabs.FESTIVITIES_TITLE_KEY, "节庆用品");
        add(ModCreativeModeTabs.FIRECRACKERS_TITLE_KEY, "鞭炮");
        add(CreativeTabLayout.ALL_TITLE_KEY, "全部");
        add(CreativeTabLayout.OTHER_TITLE_KEY, "其他");
        add(CreativeTabLayout.SELECT_CATEGORY_KEY, "选择分类");
    }
}
