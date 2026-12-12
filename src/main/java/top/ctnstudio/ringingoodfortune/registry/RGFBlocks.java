package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;

public final class RGFBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RingInGoodFortune.MOD_ID);

	public static final DeferredBlock<FirecrackerBlock> FIRECRACKER = BLOCKS.registerBlock(
			"firecracker", FirecrackerBlock::new, () -> bambooProperties(0.2F));
	public static final DeferredBlock<FirecrackerBlock> WATER_FIRECRACKER = BLOCKS.registerBlock(
			"water_firecracker", FirecrackerBlock::new, () -> bambooProperties(0.2F));
	public static final DeferredBlock<FirecrackerBlock> MATCH_CRACKER = BLOCKS.registerBlock(
			"match_cracker", FirecrackerBlock::new, () -> bambooProperties(0.2F));

	public static final DeferredBlock<TwoStageFirecrackerBlock> TWO_STAGE_FIRECRACKER = BLOCKS.registerBlock(
			"two_stage_firecracker", TwoStageFirecrackerBlock::new, () -> bambooProperties(0.25F));

	public static final DeferredBlock<FestivalFireworkBlock> FESTIVAL_FIREWORK = BLOCKS.registerBlock(
			"festival_firework", FestivalFireworkBlock::new, () -> bambooProperties(0.3F));

	public static final DeferredBlock<BigFireworkBlock> BIG_FIREWORK = BLOCKS.registerBlock(
			"big_firework", BigFireworkBlock::new, () -> bambooProperties(0.5F));
	public static final DeferredBlock<GeoPropBlock> LIGHTER = BLOCKS.registerBlock(
			"lighter", properties -> new GeoPropBlock(properties, Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0)),
			() -> blockProperties(0.5F, SoundType.METAL));

	public static final DeferredBlock<SimpleFireworkBlock> FIRECRACKER_STRING = BLOCKS.registerBlock(
			"firecracker_string", properties -> new SimpleFireworkBlock(
					properties, SimpleFireworkBlock.Kind.FIRECRACKER_STRING),
			() -> bambooProperties(0.25F));

	public static final DeferredBlock<SimpleFireworkBlock> EXPLOSIVE_BAMBOO = BLOCKS.registerBlock(
			"explosive_bamboo", properties -> new SimpleFireworkBlock(
					properties, SimpleFireworkBlock.Kind.EXPLOSIVE_BAMBOO),
			() -> bambooProperties(0.3F));

	public static final DeferredBlock<FuseWireBlock> FUSE = BLOCKS.registerBlock(
			"fuse", properties -> new FuseWireBlock(properties, FuseWireBlock.Tier.STANDARD),
			RGFBlocks::fuseProperties);
	public static final DeferredBlock<FuseWireBlock> FAST_FUSE = BLOCKS.registerBlock(
			"fast_fuse", properties -> new FuseWireBlock(properties, FuseWireBlock.Tier.FAST),
			RGFBlocks::fuseProperties);
	public static final DeferredBlock<FuseWireBlock> STRONG_FUSE = BLOCKS.registerBlock(
			"strong_fuse", properties -> new FuseWireBlock(properties, FuseWireBlock.Tier.STRONG),
			RGFBlocks::fuseProperties);

	public static final DeferredBlock<Block> BIG_RED_CRACKER = planned("big_red_cracker");
	public static final DeferredBlock<Block> RED_LANTERN = planned("red_lantern");
	public static final DeferredBlock<Block> PAPER_CUT = planned("paper_cut");
	public static final DeferredBlock<Block> COUPLET_UPPER = planned("couplet_upper");
	public static final DeferredBlock<Block> COUPLET_LOWER = planned("couplet_lower");
	public static final DeferredBlock<Block> COUPLET_BANNER = planned("couplet_banner");
	public static final DeferredBlock<Block> FU = planned("fu");
	public static final DeferredBlock<Block> INVERTED_FU = planned("inverted_fu");
	public static final DeferredBlock<Block> QIN_QIONG_PRINT = planned("qin_qiong_print");
	public static final DeferredBlock<Block> YUCHI_GONG_PRINT = planned("yuchi_gong_print");
	public static final DeferredBlock<Block> ZHONG_KUI_PRINT = planned("zhong_kui_print");
	public static final DeferredBlock<Block> CAISHEN_PRINT = planned("caishen_print");
	public static final DeferredBlock<Block> WHOLE_FISH = planned("whole_fish");
	public static final DeferredBlock<Block> POON_CHOI = planned("poon_choi");
	public static final DeferredBlock<Block> RICE_CAKE = planned("rice_cake");
	public static final DeferredBlock<Block> KITCHEN_GOD_ALTAR = planned("kitchen_god_altar");
	public static final DeferredBlock<Block> CAISHEN_STATUE = planned("caishen_statue");
	public static final DeferredBlock<Block> GUZHENG_STAND = planned("guzheng_stand");
	public static final DeferredBlock<Block> FESTIVAL_LANTERN = planned("festival_lantern");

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
				.instabreak()
				.sound(SoundType.WOOL)
				.noOcclusion();
	}

	private static DeferredBlock<Block> planned(String name) {
		return BLOCKS.registerBlock(name, Block::new, () -> BlockBehaviour.Properties.of()
				.strength(0.3F)
				.noOcclusion());
	}
}
