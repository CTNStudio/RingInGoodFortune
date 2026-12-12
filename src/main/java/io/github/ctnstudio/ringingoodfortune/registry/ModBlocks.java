package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.geo.GeoPropBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RingInGoodFortune.MOD_ID);

	public static final DeferredBlock<FirecrackerBlock> FIRECRACKER = BLOCKS.register(
			"firecracker", id -> new FirecrackerBlock(bambooProperties(0.2F).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<FirecrackerBlock> WATER_FIRECRACKER = BLOCKS.register(
			"water_firecracker", id -> new FirecrackerBlock(bambooProperties(0.2F).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<FirecrackerBlock> MATCH_CRACKER = BLOCKS.register(
			"match_cracker", id -> new FirecrackerBlock(bambooProperties(0.2F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<TwoStageFirecrackerBlock> TWO_STAGE_FIRECRACKER = BLOCKS.register(
			"two_stage_firecracker", id -> new TwoStageFirecrackerBlock(bambooProperties(0.25F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<FestivalFireworkBlock> FESTIVAL_FIREWORK = BLOCKS.register(
			"festival_firework", id -> new FestivalFireworkBlock(bambooProperties(0.3F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<BigFireworkBlock> BIG_FIREWORK = BLOCKS.register(
			"big_firework", id -> new BigFireworkBlock(bambooProperties(0.5F).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<GeoPropBlock> LIGHTER = BLOCKS.register(
			"lighter", id -> new GeoPropBlock(blockProperties(0.5F, SoundType.METAL).setId(ResourceKey.create(Registries.BLOCK, id)),
					Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0)));

	public static final DeferredBlock<SimpleFireworkBlock> FIRECRACKER_STRING = BLOCKS.register(
			"firecracker_string", id -> new SimpleFireworkBlock(
					bambooProperties(0.25F).setId(ResourceKey.create(Registries.BLOCK, id)), SimpleFireworkBlock.Kind.FIRECRACKER_STRING));

	public static final DeferredBlock<SimpleFireworkBlock> EXPLOSIVE_BAMBOO = BLOCKS.register(
			"explosive_bamboo", id -> new SimpleFireworkBlock(
					bambooProperties(0.3F).setId(ResourceKey.create(Registries.BLOCK, id)), SimpleFireworkBlock.Kind.EXPLOSIVE_BAMBOO));

	public static final DeferredBlock<FuseWireBlock> FUSE = BLOCKS.register(
			"fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.STANDARD));
	public static final DeferredBlock<FuseWireBlock> FAST_FUSE = BLOCKS.register(
			"fast_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.FAST));
	public static final DeferredBlock<FuseWireBlock> STRONG_FUSE = BLOCKS.register(
			"strong_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.STRONG));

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
				.noCollision()
				.instabreak()
				.sound(SoundType.WOOL)
				.noOcclusion();
	}

	private static DeferredBlock<Block> planned(String name) {
		return BLOCKS.register(name,
				id -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
						.strength(0.3F)
						.noOcclusion()));
	}
}
