package top.ctnstudio.ringingoodfortune.data.server.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.registry.RGFBlockTags;
import top.ctnstudio.ringingoodfortune.registry.RGFBlocks;

import java.util.concurrent.CompletableFuture;

public final class ModBlockTagsProvider extends BlockTagsProvider {
	public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
		super(output, registries, RingInGoodFortune.MOD_ID, files);
	}

	static Block[] fuses() {
		return new Block[]{RGFBlocks.FUSE.get(), RGFBlocks.FAST_FUSE.get(), RGFBlocks.STRONG_FUSE.get()};
	}

	static Block[] multiblockLanterns() {
		return new Block[]{RGFBlocks.MEDIUM_RED_LANTERN.get(), RGFBlocks.MEDIUM_FESTIVAL_LANTERN.get(),
				RGFBlocks.LARGE_RED_LANTERN.get(), RGFBlocks.LARGE_FESTIVAL_LANTERN.get()};
	}

	static Block[] writablePapers() {
		return new Block[]{RGFBlocks.VERTICAL_COUPLET.get(), RGFBlocks.COUPLET_BANNER.get(), RGFBlocks.DIAMOND_PAINTING.get()};
	}

	@Override
	protected void addTags(HolderLookup.@NotNull Provider lookup) {
		tag(RGFBlockTags.FIRECRACKERS).add(
				RGFBlocks.FIRECRACKER.get(), RGFBlocks.MATCH_CRACKER.get(), RGFBlocks.BIG_RED_CRACKER.get(),
				RGFBlocks.TWO_STAGE_FIRECRACKER.get(), RGFBlocks.EXPLOSIVE_BAMBOO.get(), RGFBlocks.FIRECRACKER_STRING.get());
		tag(RGFBlockTags.FIREWORKS).add(RGFBlocks.FESTIVAL_FIREWORK.get(), RGFBlocks.BIG_FIREWORK.get());
		tag(RGFBlockTags.PYROTECHNICS).addTag(RGFBlockTags.FIRECRACKERS).addTag(RGFBlockTags.FIREWORKS);
		tag(RGFBlockTags.FUSES).add(fuses());
		tag(RGFBlockTags.MULTIBLOCK_LANTERNS).add(multiblockLanterns());
		tag(RGFBlockTags.LANTERNS).addTag(RGFBlockTags.MULTIBLOCK_LANTERNS)
				.add(RGFBlocks.RED_LANTERN.get(), RGFBlocks.FESTIVAL_LANTERN.get());
		tag(RGFBlockTags.WRITABLE_PAPERS).add(writablePapers());
		tag(RGFBlockTags.PAPER_DECORATIONS).addTag(RGFBlockTags.WRITABLE_PAPERS)
				.add(RGFBlocks.FU.get(), RGFBlocks.PAPER_CUT.get());
	}
}
