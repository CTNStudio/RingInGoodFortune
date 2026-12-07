package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class ZhCnLanguageProvider extends LanguageProvider {
    public ZhCnLanguageProvider(PackOutput output) {
        super(output, RingInGoodFortune.MOD_ID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        add(ModBlocks.FIRECRACKER.get(), "小鞭炮");
        add(ModEntityTypes.THROWN_FIRECRACKER.get(), "小鞭炮");
        add(ModCreativeModeTabs.TITLE_KEY, "年声送福");
    }
}
