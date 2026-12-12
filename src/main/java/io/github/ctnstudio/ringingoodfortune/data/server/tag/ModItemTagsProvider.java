package io.github.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.registry.ModItemTags;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;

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
				ModItems.WATER_FIRECRACKER.get(),
				ModItems.MATCH_CRACKER.get(),
				ModItems.TWO_STAGE_FIRECRACKER.get(),
				ModItems.SNAP_CRACKER.get(),
				ModItems.FIRECRACKER_STRING.get(),
				ModItems.EXPLOSIVE_BAMBOO.get());

		tag(ModItemTags.FIREWORKS).add(
				ModItems.FESTIVAL_FIREWORK.get(),
				ModItems.BIG_FIREWORK.get(),
				ModItems.TWO_STAGE_FIRECRACKER.get());

		tag(ModItemTags.WAXABLE).add(
				ModItems.FIRECRACKER.get(),
				ModItems.WATER_FIRECRACKER.get(),
				ModItems.MATCH_CRACKER.get(),
				ModItems.SPARKLER.get(),
				ModItems.FESTIVAL_FIREWORK.get(),
				ModItems.BIG_FIREWORK.get(),
				ModItems.TWO_STAGE_FIRECRACKER.get());

		tag(ModItemTags.UNWAXABLE).add(
				ModItems.FIRECRACKER.get(),
				ModItems.WATER_FIRECRACKER.get(),
				ModItems.MATCH_CRACKER.get(),
				ModItems.SPARKLER.get(),
				ModItems.FESTIVAL_FIREWORK.get(),
				ModItems.BIG_FIREWORK.get(),
				ModItems.TWO_STAGE_FIRECRACKER.get());
	}
}
