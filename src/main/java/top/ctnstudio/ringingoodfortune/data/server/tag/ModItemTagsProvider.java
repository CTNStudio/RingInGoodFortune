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
		tag(ModItemTags.CHARGEABLE_FIRECRACKERS).add(ModItems.FIRECRACKER.get(), ModItems.MATCH_CRACKER.get());
		tag(ModItemTags.THROWABLE_FIRECRACKERS).addTag(ModItemTags.CHARGEABLE_FIRECRACKERS)
				.add(ModItems.SNAP_CRACKER.get());
		tag(ModItemTags.PLACEABLE_FIRECRACKERS).addTag(ModItemTags.CHARGEABLE_FIRECRACKERS)
				.add(ModItems.BIG_FIRECRACKERS.get(), ModItems.BIG_RED_CRACKER.get(), ModItems.TWO_STAGE_FIRECRACKER.get(),
						ModItems.EXPLOSIVE_BAMBOO.get(), ModItems.FIRECRACKER_STRING.get());
		tag(ModItemTags.FIRECRACKERS).addTag(ModItemTags.PLACEABLE_FIRECRACKERS).addTag(ModItemTags.THROWABLE_FIRECRACKERS);
		tag(ModItemTags.FIREWORK_TUBES).add(ModItems.FESTIVAL_FIREWORK.get(), ModItems.BIG_FIREWORK.get());
		tag(ModItemTags.FIREWORKS).addTag(ModItemTags.FIREWORK_TUBES);
		tag(ModItemTags.PYROTECHNICS).addTag(ModItemTags.FIRECRACKERS).addTag(ModItemTags.FIREWORKS);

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
