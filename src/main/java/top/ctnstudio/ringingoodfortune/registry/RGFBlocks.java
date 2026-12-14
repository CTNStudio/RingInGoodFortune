package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.decoration.ClusterLantern;
import net.minecraft.world.level.material.PushReaction;
import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.common.decoration.DoorPrintBlock;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;

public final class RGFBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RingInGoodFortune.MOD_ID);

	public static final DeferredBlock<FirecrackerBlock> FIRECRACKER = BLOCKS.register(
			"firecracker", () -> new FirecrackerBlock(bambooProperties(0.2F)));
	public static final DeferredBlock<FirecrackerBlock> MATCH_CRACKER = BLOCKS.register(
			"match_cracker", () -> new FirecrackerBlock(bambooProperties(0.2F)));

	public static final DeferredBlock<TwoStageFirecrackerBlock> TWO_STAGE_FIRECRACKER = BLOCKS.register(
			"two_stage_firecracker", () -> new TwoStageFirecrackerBlock(bambooProperties(0.25F)));

	public static final DeferredBlock<FestivalFireworkBlock> FESTIVAL_FIREWORK = BLOCKS.register(
			"festival_firework", () -> new FestivalFireworkBlock(bambooProperties(0.3F)));

	public static final DeferredBlock<BigFireworkBlock> BIG_FIREWORK = BLOCKS.register(
			"big_firework", () -> new BigFireworkBlock(bambooProperties(0.5F)));

	public static final DeferredBlock<SimpleFireworkBlock> FIRECRACKER_STRING = BLOCKS.register(
			"firecracker_string", () -> new SimpleFireworkBlock(
					bambooProperties(0.25F), SimpleFireworkBlock.Kind.FIRECRACKER_STRING));

	public static final DeferredBlock<SimpleFireworkBlock> EXPLOSIVE_BAMBOO = BLOCKS.register(
			"explosive_bamboo", () -> new SimpleFireworkBlock(
					bambooProperties(0.3F), SimpleFireworkBlock.Kind.EXPLOSIVE_BAMBOO));

	public static final DeferredBlock<FuseWireBlock> FUSE = BLOCKS.register(
			"fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.STANDARD));
	public static final DeferredBlock<FuseWireBlock> FAST_FUSE = BLOCKS.register(
			"fast_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.FAST));
	public static final DeferredBlock<FuseWireBlock> STRONG_FUSE = BLOCKS.register(
			"strong_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.STRONG));

	public static final DeferredBlock<FestivalFixture.Lantern> RED_LANTERN = BLOCKS.register(
			"red_lantern", () -> new FestivalFixture.Lantern(fuseProperties()
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<FestivalFixture.Lantern> FESTIVAL_LANTERN = BLOCKS.register(
			"festival_lantern", () -> new FestivalFixture.Lantern(fuseProperties()
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Medium> MEDIUM_RED_LANTERN = BLOCKS.register(
			"medium_red_lantern", () -> new ClusterLantern.Medium(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Large> LARGE_RED_LANTERN = BLOCKS.register(
			"large_red_lantern", () -> new ClusterLantern.Large(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Medium> MEDIUM_FESTIVAL_LANTERN = BLOCKS.register(
			"medium_festival_lantern", () -> new ClusterLantern.Medium(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Large> LARGE_FESTIVAL_LANTERN = BLOCKS.register(
			"large_festival_lantern", () -> new ClusterLantern.Large(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<FestivalFixture.Burner> INCENSE_BURNER = BLOCKS.register(
			"incense_burner", () -> new FestivalFixture.Burner(blockProperties(0.5F, SoundType.STONE)
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<FestivalFixture.Stick> INCENSE = BLOCKS.register(
			"incense", () -> new FestivalFixture.Stick(fuseProperties()
					.lightLevel(FestivalFixture::light)));

	public static final DeferredBlock<Block> BIG_RED_CRACKER = BLOCKS.register(
			"big_red_cracker", () -> new BigRedCrackerBlock(BlockBehaviour.Properties.of()
					.strength(0.3F).noOcclusion()));
	public static final DeferredBlock<Block> PAPER_CUT = planned("paper_cut");
	public static final DeferredBlock<PaperBlock> VERTICAL_COUPLET = BLOCKS.register(
			"vertical_couplet", () -> new PaperBlock.Strip(fuseProperties().dynamicShape()));
	public static final DeferredBlock<PaperBlock> COUPLET_BANNER = BLOCKS.register(
			"couplet_banner", () -> new PaperBlock.Strip(fuseProperties().dynamicShape()));
	public static final DeferredBlock<PaperBlock> FU = BLOCKS.register(
			"fu", () -> new PaperBlock(fuseProperties().dynamicShape()));
	public static final DeferredBlock<PaperBlock> DIAMOND_PAINTING = BLOCKS.register(
			"diamond_painting", () -> new PaperBlock(fuseProperties().dynamicShape()));
	public static final DeferredBlock<DoorPrintBlock> QIN_QIONG_PRINT = BLOCKS.register(
			"qin_qiong_print", () -> new DoorPrintBlock(fuseProperties().dynamicShape()));
	public static final DeferredBlock<DoorPrintBlock> YUCHI_GONG_PRINT = BLOCKS.register(
			"yuchi_gong_print", () -> new DoorPrintBlock(fuseProperties().dynamicShape()));
	public static final DeferredBlock<Block> ZHONG_KUI_PRINT = planned("zhong_kui_print");
	public static final DeferredBlock<Block> CAISHEN_PRINT = planned("caishen_print");
	public static final DeferredBlock<Block> WHOLE_FISH = planned("whole_fish");
	public static final DeferredBlock<Block> POON_CHOI = planned("poon_choi");
	public static final DeferredBlock<Block> RICE_CAKE = planned("rice_cake");
	public static final DeferredBlock<Block> KITCHEN_GOD_ALTAR = planned("kitchen_god_altar");
	public static final DeferredBlock<Block> CAISHEN_STATUE = planned("caishen_statue");
	public static final DeferredBlock<Block> GUZHENG_STAND = planned("guzheng_stand");

	private static BlockBehaviour.Properties blockProperties(float strength, SoundType sound) {
		return BlockBehaviour.Properties.of()
				.strength(strength)
				.sound(sound)
				.noOcclusion();
	}

	private static BlockBehaviour.Properties bambooProperties(float strength) {
		return blockProperties(strength, SoundType.BAMBOO);
	}

	private static BlockBehaviour.Properties fuseProperties() {
		return BlockBehaviour.Properties.of()
				.noCollission()
				.instabreak()
				.sound(SoundType.WOOL)
				.noOcclusion();
	}

	private static DeferredBlock<Block> planned(String name) {
		return BLOCKS.register(name,
				() -> new Block(BlockBehaviour.Properties.of()
						.strength(0.3F)
						.noOcclusion()));
	}
}
