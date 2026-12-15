package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.RGFItemTags;
import top.ctnstudio.ringingoodfortune.registry.RGFItems;

import java.util.Arrays;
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
		tag(RGFItemTags.CHARGEABLE_FIRECRACKERS).add(RGFItems.FIRECRACKER_NORMAL.get(), RGFItems.FIRECRACKER_MATCH.get());
		tag(RGFItemTags.THROWABLE_FIRECRACKERS).addTag(RGFItemTags.CHARGEABLE_FIRECRACKERS)
				.add(RGFItems.FIRECRACKER_SNAP.get());
		tag(RGFItemTags.PLACEABLE_FIRECRACKERS).addTag(RGFItemTags.CHARGEABLE_FIRECRACKERS)
				.add(RGFItems.FIRECRACKER_LARGE.get(), RGFItems.FIRECRACKER_BIG_RED.get(), RGFItems.FIRECRACKER_TWO_STAGE.get(),
						RGFItems.FIRECRACKER_CHAIN.get());
		tag(RGFItemTags.FIRECRACKERS).addTag(RGFItemTags.PLACEABLE_FIRECRACKERS).addTag(RGFItemTags.THROWABLE_FIRECRACKERS);
		tag(RGFItemTags.FIREWORK_TUBES).add(RGFItems.FIREWORK_TUBE_LONG.get(), RGFItems.FIREWORK_TUBE_NORMAL.get(), RGFItems.FIREWORK_TUBE_LARGE.get());
		tag(RGFItemTags.FIREWORKS).addTag(RGFItemTags.FIRECRACKERS).addTag(RGFItemTags.FIREWORK_TUBES)
				.add(Items.FIREWORK_ROCKET, RGFItems.FIREWORK_SPARKLER.get());
		tag(RGFItemTags.PYROTECHNICS).addTag(RGFItemTags.FIREWORKS);

		tag(RGFItemTags.STICKY_TARGETS).add(RGFItems.FIRECRACKER_NORMAL.get());
		tag(RGFItemTags.WAXABLE_ITEMS).addTag(RGFItemTags.PLACEABLE_FIRECRACKERS).addTag(RGFItemTags.FIREWORK_TUBES);
		tag(RGFItemTags.UNWAXABLE_ITEMS).addTag(RGFItemTags.WAXABLE_ITEMS);
		tag(RGFItemTags.FUSES).add(items(ModBlockTagsProvider.fuses()));
		tag(RGFItemTags.MULTIBLOCK_LANTERNS).add(items(ModBlockTagsProvider.multiblockLanterns()));
		tag(RGFItemTags.LANTERNS).addTag(RGFItemTags.MULTIBLOCK_LANTERNS)
				.add(RGFItems.RED_LANTERN.get(), RGFItems.FESTIVAL_LANTERN.get());
		tag(RGFItemTags.WRITABLE_PAPERS).add(items(ModBlockTagsProvider.writablePapers()));
		tag(RGFItemTags.PAPER_DECORATIONS).addTag(RGFItemTags.WRITABLE_PAPERS)
				.add(RGFItems.FU.get(), RGFItems.PAPER_CUT.get());
		tag(RGFItemTags.IGNITERS).add(Items.TORCH, Items.SOUL_TORCH, Items.FIRE_CHARGE, RGFItems.LIGHTER.get())
				.addTag(Tags.Items.TOOLS_IGNITER);
	}

	private static Item[] items(Block[] blocks) {
		return Arrays.stream(blocks).map(Block::asItem).toArray(Item[]::new);
	}
}
