package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.api.creative.CreativeTabLayout;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class EnUsLanguageProvider extends LanguageProvider {
    public EnUsLanguageProvider(PackOutput output) {
        super(output, RingInGoodFortune.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(ModBlocks.FIRECRACKER.get(), "Small Firecracker");
        add(ModBlocks.FESTIVAL_FIREWORK.get(), "Festival Firework");
        add(ModBlocks.BIG_FIREWORK.get(), "Big Firework");
        add(ModItems.SNAP_CRACKER.get(), "Snap Cracker");
        add(ModItems.SPARKLER.get(), "Sparkler");
        add(ModEntityTypes.THROWN_FIRECRACKER.get(), "Small Firecracker");
        add(ModEntityTypes.THROWN_SNAP_CRACKER.get(), "Snap Cracker");
        add(ModEntityTypes.FESTIVAL_FIREWORK.get(), "Festival Firework");
        add(ModEntityTypes.RIDEABLE_FIREWORK.get(), "Big Firework");
        add(ModCreativeModeTabs.TITLE_KEY, "Ring in Good Fortune");
        add(ModCreativeModeTabs.FESTIVITIES_TITLE_KEY, "Festive Supplies");
        add(ModCreativeModeTabs.FIRECRACKERS_TITLE_KEY, "Firecrackers");
        add(CreativeTabLayout.ALL_TITLE_KEY, "All");
        add(CreativeTabLayout.OTHER_TITLE_KEY, "Other");
        add(CreativeTabLayout.SELECT_CATEGORY_KEY, "Select Category");
    }
}
