package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.ModItemTags;
import top.ctnstudio.ringingoodfortune.registry.ModItems;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public final class ModItemTagsProvider extends ItemTagsProvider {
	public ModItemTagsProvider(
			PackOutput output,
			CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, RingInGoodFortune.MOD_ID);
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(ModItemTags.CHARGEABLE_FIRECRACKERS).add(ModItems.FIRECRACKER_NORMAL.get(), ModItems.FIRECRACKER_MATCH.get());
		tag(ModItemTags.THROWABLE_FIRECRACKERS).addTag(ModItemTags.CHARGEABLE_FIRECRACKERS)
				.add(ModItems.FIRECRACKER_SNAP.get());
		tag(ModItemTags.PLACEABLE_FIRECRACKERS).addTag(ModItemTags.CHARGEABLE_FIRECRACKERS)
				.add(ModItems.FIRECRACKER_LARGE.get(), ModItems.FIRECRACKER_BIG_RED.get(), ModItems.FIRECRACKER_TWO_STAGE.get(),
						ModItems.FIRECRACKER_CHAIN.get());
		tag(ModItemTags.FIRECRACKERS).addTag(ModItemTags.PLACEABLE_FIRECRACKERS).addTag(ModItemTags.THROWABLE_FIRECRACKERS);
		tag(ModItemTags.FIREWORK_TUBES).add(ModItems.FIREWORK_TUBE_LONG.get(), ModItems.FIREWORK_TUBE_NORMAL.get(), ModItems.FIREWORK_TUBE_LARGE.get());
		tag(ModItemTags.FIREWORKS).addTag(ModItemTags.FIRECRACKERS).addTag(ModItemTags.FIREWORK_TUBES)
				.add(Items.FIREWORK_ROCKET, ModItems.FIREWORK_SPARKLER.get());
		tag(ModItemTags.PYROTECHNICS).addTag(ModItemTags.FIREWORKS);

		tag(ModItemTags.STICKY_TARGETS).add(ModItems.FIRECRACKER_NORMAL.get());
		tag(ModItemTags.WAXABLE_ITEMS).addTag(ModItemTags.PLACEABLE_FIRECRACKERS).addTag(ModItemTags.FIREWORK_TUBES);
		tag(ModItemTags.UNWAXABLE_ITEMS).addTag(ModItemTags.WAXABLE_ITEMS);
		tag(ModItemTags.FUSES).add(items(ModBlockTagsProvider.fuses()));
		tag(ModItemTags.MULTIBLOCK_LANTERNS).add(items(ModBlockTagsProvider.multiblockLanterns()));
		tag(ModItemTags.LANTERNS).addTag(ModItemTags.MULTIBLOCK_LANTERNS)
				.add(ModItems.RED_LANTERN.get(), ModItems.FESTIVAL_LANTERN.get());
		tag(ModItemTags.WRITABLE_PAPERS).add(items(ModBlockTagsProvider.writablePapers()));
		tag(ModItemTags.PAPER_DECORATIONS).addTag(ModItemTags.WRITABLE_PAPERS)
				.add(ModItems.FU.get(), ModItems.PAPER_CUT.get());
		tag(ModItemTags.IGNITERS).add(Items.TORCH, Items.SOUL_TORCH, Items.FIRE_CHARGE, ModItems.LIGHTER.get())
				.addTag(Tags.Items.TOOLS_IGNITER);
	}

	private static Item[] items(Block[] blocks) {
		return Arrays.stream(blocks).map(Block::asItem).toArray(Item[]::new);
	}
}
