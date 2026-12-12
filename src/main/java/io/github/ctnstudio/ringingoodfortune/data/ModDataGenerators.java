package io.github.ctnstudio.ringingoodfortune.data;

import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import io.github.ctnstudio.ringingoodfortune.data.client.lang.EnUsLanguageProvider;
import io.github.ctnstudio.ringingoodfortune.data.client.lang.ZhCnLanguageProvider;
import io.github.ctnstudio.ringingoodfortune.data.client.model.ModModelProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.advancement.ModAdvancementProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.loot.ModBlockLoot;
import io.github.ctnstudio.ringingoodfortune.data.server.recipe.ModRecipeProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.tag.ModEntityTypeTagsProvider;
import io.github.ctnstudio.ringingoodfortune.data.server.tag.ModItemTagsProvider;

import java.util.List;
import java.util.Set;

public final class ModDataGenerators {
	public static void gatherClient(GatherDataEvent.Client event) {
		var output = event.getGenerator().getPackOutput();

		event.addProvider(new ModModelProvider(output));
		event.addProvider(new EnUsLanguageProvider(output));
		event.addProvider(new ZhCnLanguageProvider(output));
	}

	public static void gatherServer(GatherDataEvent.Server event) {
		var output = event.getGenerator().getPackOutput();
		var registries = event.getLookupProvider();

		event.addProvider(new ModEntityTypeTagsProvider(output, registries));
		event.addProvider(new ModItemTagsProvider(output, registries));
		event.addProvider(new ModRecipeProvider.Runner(output, registries));
		event.addProvider(new AdvancementProvider(output, registries, List.of(new ModAdvancementProvider())));
		event.addProvider(new LootTableProvider(output, Set.of(),
				List.of(new LootTableProvider.SubProviderEntry(ModBlockLoot::new, LootContextParamSets.BLOCK)),
				registries));
	}
}
