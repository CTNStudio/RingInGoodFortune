package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.ModBlockTags;
import top.ctnstudio.ringingoodfortune.registry.ModBlocks;

import java.util.concurrent.CompletableFuture;

public final class ModBlockTagsProvider extends BlockTagsProvider {
	public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries, RingInGoodFortune.MOD_ID);
	}

	static Block[] fuses() {
		return new Block[]{ModBlocks.FUSE.get(), ModBlocks.FAST_FUSE.get(), ModBlocks.STRONG_FUSE.get()};
	}

	static Block[] multiblockLanterns() {
		return new Block[]{ModBlocks.MEDIUM_RED_LANTERN.get(), ModBlocks.MEDIUM_FESTIVAL_LANTERN.get(),
				ModBlocks.LARGE_RED_LANTERN.get(), ModBlocks.LARGE_FESTIVAL_LANTERN.get()};
	}

	static Block[] writablePapers() {
		return new Block[]{ModBlocks.VERTICAL_COUPLET.get(), ModBlocks.COUPLET_BANNER.get(), ModBlocks.DIAMOND_PAINTING.get()};
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(ModBlockTags.FIRECRACKERS).add(
				ModBlocks.FIRECRACKER.get(), ModBlocks.MATCH_CRACKER.get(), ModBlocks.BIG_RED_CRACKER.get(),
				ModBlocks.TWO_STAGE_FIRECRACKER.get(), ModBlocks.EXPLOSIVE_BAMBOO.get(), ModBlocks.FIRECRACKER_STRING.get());
		tag(ModBlockTags.FIREWORKS).add(ModBlocks.FESTIVAL_FIREWORK.get(), ModBlocks.BIG_FIREWORK.get());
		tag(ModBlockTags.PYROTECHNICS).addTag(ModBlockTags.FIRECRACKERS).addTag(ModBlockTags.FIREWORKS);
		tag(ModBlockTags.FUSES).add(fuses());
		tag(ModBlockTags.MULTIBLOCK_LANTERNS).add(multiblockLanterns());
		tag(ModBlockTags.LANTERNS).addTag(ModBlockTags.MULTIBLOCK_LANTERNS)
				.add(ModBlocks.RED_LANTERN.get(), ModBlocks.FESTIVAL_LANTERN.get());
		tag(ModBlockTags.WRITABLE_PAPERS).add(writablePapers());
		tag(ModBlockTags.PAPER_DECORATIONS).addTag(ModBlockTags.WRITABLE_PAPERS)
				.add(ModBlocks.FU.get(), ModBlocks.PAPER_CUT.get());
	}
}
