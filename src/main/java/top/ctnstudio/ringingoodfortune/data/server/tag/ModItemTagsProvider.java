package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.RGFItemTags;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

import java.util.concurrent.CompletableFuture;

public final class ModItemTagsProvider extends ItemTagsProvider {
	public ModItemTagsProvider(
			PackOutput output,
			CompletableFuture<HolderLookup.Provider> registries,
			CompletableFuture<TagLookup<Block>> blockTags,
			@Nullable ExistingFileHelper existingFiles) {
		super(output, registries, blockTags, RingInGoodFortune.MOD_ID, existingFiles);
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(RGFItemTags.FIRECRACKERS).add(
				RGFItems.FIRECRACKER.get(),
				RGFItems.WATER_FIRECRACKER.get(),
				RGFItems.MATCH_CRACKER.get(),
				RGFItems.TWO_STAGE_FIRECRACKER.get(),
				RGFItems.SNAP_CRACKER.get(),
				RGFItems.FIRECRACKER_STRING.get(),
				RGFItems.EXPLOSIVE_BAMBOO.get());

		tag(RGFItemTags.FIREWORKS).add(
				RGFItems.FESTIVAL_FIREWORK.get(),
				RGFItems.BIG_FIREWORK.get(),
				RGFItems.TWO_STAGE_FIRECRACKER.get());

		tag(RGFItemTags.WAXABLE).add(
				RGFItems.FIRECRACKER.get(),
				RGFItems.WATER_FIRECRACKER.get(),
				RGFItems.MATCH_CRACKER.get(),
				RGFItems.SPARKLER.get(),
				RGFItems.FESTIVAL_FIREWORK.get(),
				RGFItems.BIG_FIREWORK.get(),
				RGFItems.TWO_STAGE_FIRECRACKER.get());

		tag(RGFItemTags.UNWAXABLE).add(
				RGFItems.FIRECRACKER.get(),
				RGFItems.WATER_FIRECRACKER.get(),
				RGFItems.MATCH_CRACKER.get(),
				RGFItems.SPARKLER.get(),
				RGFItems.FESTIVAL_FIREWORK.get(),
				RGFItems.BIG_FIREWORK.get(),
				RGFItems.TWO_STAGE_FIRECRACKER.get());
	}
}
