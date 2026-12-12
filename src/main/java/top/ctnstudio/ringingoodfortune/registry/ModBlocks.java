package top.ctnstudio.ringingoodfortune.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;

public final class ModBlocks {
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RingInGoodFortune.MOD_ID);

	public static final RegistryObject<FirecrackerBlock> FIRECRACKER = BLOCKS.register(
			"firecracker", () -> new FirecrackerBlock(bambooProperties(0.2F)));
	public static final RegistryObject<FirecrackerBlock> WATER_FIRECRACKER = BLOCKS.register(
			"water_firecracker", () -> new FirecrackerBlock(bambooProperties(0.2F)));
	public static final RegistryObject<FirecrackerBlock> MATCH_CRACKER = BLOCKS.register(
			"match_cracker", () -> new FirecrackerBlock(bambooProperties(0.2F)));

	public static final RegistryObject<TwoStageFirecrackerBlock> TWO_STAGE_FIRECRACKER = BLOCKS.register(
			"two_stage_firecracker", () -> new TwoStageFirecrackerBlock(bambooProperties(0.25F)));

	public static final RegistryObject<FestivalFireworkBlock> FESTIVAL_FIREWORK = BLOCKS.register(
			"festival_firework", () -> new FestivalFireworkBlock(bambooProperties(0.3F)));

	public static final RegistryObject<BigFireworkBlock> BIG_FIREWORK = BLOCKS.register(
			"big_firework", () -> new BigFireworkBlock(bambooProperties(0.5F)));
	public static final RegistryObject<GeoPropBlock> LIGHTER = BLOCKS.register(
			"lighter", () -> new GeoPropBlock(blockProperties(0.5F, SoundType.METAL),
					Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0)));

	public static final RegistryObject<SimpleFireworkBlock> FIRECRACKER_STRING = BLOCKS.register(
			"firecracker_string", () -> new SimpleFireworkBlock(
					bambooProperties(0.25F), SimpleFireworkBlock.Kind.FIRECRACKER_STRING));

	public static final RegistryObject<SimpleFireworkBlock> EXPLOSIVE_BAMBOO = BLOCKS.register(
			"explosive_bamboo", () -> new SimpleFireworkBlock(
					bambooProperties(0.3F), SimpleFireworkBlock.Kind.EXPLOSIVE_BAMBOO));

	public static final RegistryObject<FuseWireBlock> FUSE = BLOCKS.register(
			"fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.STANDARD));
	public static final RegistryObject<FuseWireBlock> FAST_FUSE = BLOCKS.register(
			"fast_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.FAST));
	public static final RegistryObject<FuseWireBlock> STRONG_FUSE = BLOCKS.register(
			"strong_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.STRONG));

	public static final RegistryObject<Block> BIG_RED_CRACKER = planned("big_red_cracker");
	public static final RegistryObject<Block> RED_LANTERN = planned("red_lantern");
	public static final RegistryObject<Block> PAPER_CUT = planned("paper_cut");
	public static final RegistryObject<Block> COUPLET_UPPER = planned("couplet_upper");
	public static final RegistryObject<Block> COUPLET_LOWER = planned("couplet_lower");
	public static final RegistryObject<Block> COUPLET_BANNER = planned("couplet_banner");
	public static final RegistryObject<Block> FU = planned("fu");
	public static final RegistryObject<Block> INVERTED_FU = planned("inverted_fu");
	public static final RegistryObject<Block> QIN_QIONG_PRINT = planned("qin_qiong_print");
	public static final RegistryObject<Block> YUCHI_GONG_PRINT = planned("yuchi_gong_print");
	public static final RegistryObject<Block> ZHONG_KUI_PRINT = planned("zhong_kui_print");
	public static final RegistryObject<Block> CAISHEN_PRINT = planned("caishen_print");
	public static final RegistryObject<Block> WHOLE_FISH = planned("whole_fish");
	public static final RegistryObject<Block> POON_CHOI = planned("poon_choi");
	public static final RegistryObject<Block> RICE_CAKE = planned("rice_cake");
	public static final RegistryObject<Block> KITCHEN_GOD_ALTAR = planned("kitchen_god_altar");
	public static final RegistryObject<Block> CAISHEN_STATUE = planned("caishen_statue");
	public static final RegistryObject<Block> GUZHENG_STAND = planned("guzheng_stand");
	public static final RegistryObject<Block> FESTIVAL_LANTERN = planned("festival_lantern");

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

	private static RegistryObject<Block> planned(String name) {
		return BLOCKS.register(name,
				() -> new Block(BlockBehaviour.Properties.of()
						.strength(0.3F)
						.noOcclusion()));
	}
}
