package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.firework.ShowBlock;
import top.ctnstudio.ringingoodfortune.common.decoration.ClusterLantern;
import net.minecraft.world.level.material.PushReaction;
import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.common.decoration.DoorPrintBlock;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperBlock;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.LargeFireworkTubeBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.FireworkTubeBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.FirecrackerChainBlock;
import top.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RingInGoodFortune.MOD_ID);

	public static final DeferredBlock<FirecrackerBlock> FIRECRACKER_NORMAL = BLOCKS.register(
			"firecracker_normal", id -> new FirecrackerBlock(bambooProperties(0.2F).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<FirecrackerBlock> FIRECRACKER_MATCH = BLOCKS.register(
			"firecracker_match", id -> new FirecrackerBlock(bambooProperties(0.2F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<TwoStageFirecrackerBlock> FIRECRACKER_TWO_STAGE = BLOCKS.register(
			"firecracker_two_stage", id -> new TwoStageFirecrackerBlock(bambooProperties(0.25F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<ShowBlock> FIREWORK_RACK = BLOCKS.register(
			"firework_rack", id -> new ShowBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.WOOD).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<ShowBlock> FIREWORK_WORKBENCH = BLOCKS.register(
			"firework_workbench", id -> new ShowBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.WOOD).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<FireworkTubeBlock> FIREWORK_TUBE_NORMAL = BLOCKS.register(
			"firework_tube_normal", id -> new FireworkTubeBlock(bambooProperties(0.3F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<LargeFireworkTubeBlock> FIREWORK_TUBE_LARGE = BLOCKS.register(
			"firework_tube_large", id -> new LargeFireworkTubeBlock(bambooProperties(0.5F).setId(ResourceKey.create(Registries.BLOCK, id))));

	public static final DeferredBlock<FirecrackerChainBlock> FIRECRACKER_CHAIN = BLOCKS.register(
			"firecracker_chain", id -> new FirecrackerChainBlock(
					bambooProperties(0.25F).setId(ResourceKey.create(Registries.BLOCK, id))));


	public static final DeferredBlock<FuseWireBlock> FUSE = BLOCKS.register(
			"fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.STANDARD));
	public static final DeferredBlock<FuseWireBlock> FAST_FUSE = BLOCKS.register(
			"fast_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.FAST));
	public static final DeferredBlock<FuseWireBlock> STRONG_FUSE = BLOCKS.register(
			"strong_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.STRONG));

	public static final DeferredBlock<FestivalFixture.Lantern> RED_LANTERN = BLOCKS.register(
			"red_lantern", id -> new FestivalFixture.Lantern(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<FestivalFixture.Lantern> FESTIVAL_LANTERN = BLOCKS.register(
			"festival_lantern", id -> new FestivalFixture.Lantern(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Medium> MEDIUM_RED_LANTERN = BLOCKS.register(
			"medium_red_lantern", id -> new ClusterLantern.Medium(fuseProperties().pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Large> LARGE_RED_LANTERN = BLOCKS.register(
			"large_red_lantern", id -> new ClusterLantern.Large(fuseProperties().pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Medium> MEDIUM_FESTIVAL_LANTERN = BLOCKS.register(
			"medium_festival_lantern", id -> new ClusterLantern.Medium(fuseProperties().pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<ClusterLantern.Large> LARGE_FESTIVAL_LANTERN = BLOCKS.register(
			"large_festival_lantern", id -> new ClusterLantern.Large(fuseProperties().pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<FestivalFixture.Burner> INCENSE_BURNER = BLOCKS.register(
			"incense_burner", id -> new FestivalFixture.Burner(blockProperties(0.5F, SoundType.STONE).setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));
	public static final DeferredBlock<FestivalFixture.Stick> INCENSE = BLOCKS.register(
			"incense", id -> new FestivalFixture.Stick(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id))
					.lightLevel(FestivalFixture::light)));

	public static final DeferredBlock<Block> FIRECRACKER_BIG_RED = BLOCKS.register(
			"firecracker_big_red", id -> new BigRedCrackerBlock(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
					.strength(0.3F).noOcclusion()));
	public static final DeferredBlock<Block> PAPER_CUT = planned("paper_cut");
	public static final DeferredBlock<PaperBlock> VERTICAL_COUPLET = BLOCKS.register(
			"vertical_couplet", id -> new PaperBlock.Strip(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<PaperBlock> COUPLET_BANNER = BLOCKS.register(
			"couplet_banner", id -> new PaperBlock.Strip(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<PaperBlock> FU = BLOCKS.register(
			"fu", id -> new PaperBlock(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<PaperBlock> DIAMOND_PAINTING = BLOCKS.register(
			"diamond_painting", id -> new PaperBlock(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<DoorPrintBlock> QIN_QIONG_PRINT = BLOCKS.register(
			"qin_qiong_print", id -> new DoorPrintBlock(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<DoorPrintBlock> YUCHI_GONG_PRINT = BLOCKS.register(
			"yuchi_gong_print", id -> new DoorPrintBlock(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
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
