package top.ctnstudio.ringingoodfortune.data;

import top.ctnstudio.ringingoodfortune.data.client.model.PaperModels;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.data.client.lang.EnUsLanguageProvider;
import top.ctnstudio.ringingoodfortune.data.client.lang.ZhCnLanguageProvider;
import top.ctnstudio.ringingoodfortune.data.client.model.ModModelProvider;
import top.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import top.ctnstudio.ringingoodfortune.data.server.loot.ModBlockLoot;
import top.ctnstudio.ringingoodfortune.data.server.recipe.ModRecipeProvider;
import top.ctnstudio.ringingoodfortune.data.server.tag.ModEntityTypeTagsProvider;
import top.ctnstudio.ringingoodfortune.data.server.tag.ModItemTagsProvider;

import java.util.List;
import java.util.Set;

public final class ModDataGenerators {
	public static void gather(GatherDataEvent event) {
		var generator = event.getGenerator();
		var output = generator.getPackOutput();
		var registries = event.getLookupProvider();
		var existingFiles = event.getExistingFileHelper();

		generator.addProvider(event.includeClient(), new ModModelProvider(output, existingFiles));
		generator.addProvider(event.includeClient(), new PaperModels(output));
		generator.addProvider(event.includeClient(), new EnUsLanguageProvider(output));
		generator.addProvider(event.includeClient(), new ZhCnLanguageProvider(output));

		generator.addProvider(event.includeServer(), new ModEntityTypeTagsProvider(output, registries, existingFiles));
		BlockTagsProvider blockTags = generator.addProvider(event.includeServer(),
				new BlockTagsProvider(output, registries, RingInGoodFortune.MOD_ID, existingFiles) {
					@Override
					protected void addTags(HolderLookup.@NotNull Provider lookup) {
					}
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
