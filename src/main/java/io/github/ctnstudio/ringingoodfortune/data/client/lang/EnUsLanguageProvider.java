package io.github.ctnstudio.ringingoodfortune.data.client.lang;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCreativeModeTabs;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class EnUsLanguageProvider extends LanguageProvider {
    public EnUsLanguageProvider(PackOutput output) {
        super(output, RingInGoodFortune.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(ModBlocks.FIRECRACKER.get(), "Small Firecracker");
        add(ModEntityTypes.THROWN_FIRECRACKER.get(), "Small Firecracker");
        add(ModCreativeModeTabs.TITLE_KEY, "Ring in Good Fortune");
    }
}
