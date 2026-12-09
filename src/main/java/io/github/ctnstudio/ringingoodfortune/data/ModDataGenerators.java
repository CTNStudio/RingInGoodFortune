package io.github.ctnstudio.ringingoodfortune.data;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.data.client.lang.EnUsLanguageProvider;
import io.github.ctnstudio.ringingoodfortune.data.client.lang.ZhCnLanguageProvider;
import io.github.ctnstudio.ringingoodfortune.data.client.model.FirecrackerModelProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.loot.ModBlockLoot;
import io.github.ctnstudio.ringingoodfortune.data.server.recipe.ModRecipeProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.tag.ModEntityTypeTagsProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.tag.ModItemTagsProvider;
import net.minecraft.core.HolderLookup;
import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGenerators {
    private ModDataGenerators() {}

    public static void gather(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var registries = event.getLookupProvider();
        var existingFiles = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new FirecrackerModelProvider(output, existingFiles));
        generator.addProvider(event.includeClient(), new EnUsLanguageProvider(output));
        generator.addProvider(event.includeClient(), new ZhCnLanguageProvider(output));

        generator.addProvider(event.includeServer(), new ModEntityTypeTagsProvider(output, registries, existingFiles));
        BlockTagsProvider blockTags = generator.addProvider(event.includeServer(),
                new BlockTagsProvider(output, registries, RingInGoodFortune.MOD_ID, existingFiles) {
                    @Override
                    protected void addTags(HolderLookup.Provider lookup) {}
                });
        generator.addProvider(event.includeServer(), new ModItemTagsProvider(output, registries,
                blockTags.contentsGetter(), existingFiles));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, registries));
        generator.addProvider(event.includeServer(), new ModAdvancementProvider(output, registries, existingFiles));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK)),
                registries));
    }
}
