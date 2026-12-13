package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModItems;
import top.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;

import java.util.concurrent.CompletableFuture;

public final class ModItemTagsProvider extends ItemTagsProvider {
	public ModItemTagsProvider(
			PackOutput output,
			CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, RingInGoodFortune.MOD_ID);
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(ModItemTags.FIRECRACKERS).add(
				ModItems.FIRECRACKER.get(),
				ModItems.BIG_FIRECRACKERS.get(),
				ModItems.BIG_RED_CRACKER.get(),
				ModItems.TWO_STAGE_FIRECRACKER.get(),
				ModItems.SNAP_CRACKER.get(),
				ModItems.EXPLOSIVE_BAMBOO.get(),
				ModItems.MATCH_CRACKER.get(),
				ModItems.FIRECRACKER_STRING.get());

		tag(ModItemTags.FIREWORKS).add(
				ModItems.FESTIVAL_FIREWORK.get(),
				ModItems.BIG_FIREWORK.get());

		Item[] coatable = FirecrackerWaterproof.coatableItems().toArray(Item[]::new);
		tag(ModItemTags.WAXABLE).add(coatable);
		tag(ModItemTags.UNWAXABLE).add(coatable);
	}
}
