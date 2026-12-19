package top.ctnstudio.yearecho.registry;

import top.ctnstudio.yearecho.common.gameplay.granular.TrashBinBlock;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainBlock;
import top.ctnstudio.yearecho.common.block.festival.CaishenStatueBlock;
import top.ctnstudio.yearecho.common.block.festival.GuzhengStandBlock;
import top.ctnstudio.yearecho.common.firework.ShowBlock;
import top.ctnstudio.yearecho.common.decoration.ClusterLantern;
import net.minecraft.world.level.material.PushReaction;
import top.ctnstudio.yearecho.common.decoration.FestivalFixture;
import top.ctnstudio.yearecho.common.decoration.DoorPrintBlock;
import top.ctnstudio.yearecho.common.decoration.PaperBlock;
import top.ctnstudio.yearecho.common.decoration.WindowCutout;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.yearecho.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.yearecho.common.block.festival.FeastBlock;
import top.ctnstudio.yearecho.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.yearecho.common.block.firework.LargeFireworkTubeBlock;
import top.ctnstudio.yearecho.common.block.firework.FireworkTubeBlock;
import top.ctnstudio.yearecho.common.block.firework.FirecrackerChainBlock;
import top.ctnstudio.yearecho.common.block.firework.TwoStageFirecrackerBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(YearEcho.MOD_ID);

	public static final DeferredBlock<GrainBlock> DUSTPAN = BLOCKS.register("dustpan", id ->
			new GrainBlock(blockProperties(.6f, SoundType.WOOD).noCollision().pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<TrashBinBlock> TRASH_BIN = BLOCKS.register("trash_bin", id ->
			new TrashBinBlock(blockProperties(1.5f, SoundType.METAL).pushReaction(PushReaction.BLOCK).setId(ResourceKey.create(Registries.BLOCK, id))));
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


	public static final DeferredBlock<FuseWireBlock> GREEN_FUSE = BLOCKS.register(
			"green_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.GREEN));
	public static final DeferredBlock<FuseWireBlock> YELLOW_FUSE = BLOCKS.register(
			"yellow_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.YELLOW));
	public static final DeferredBlock<FuseWireBlock> RED_FUSE = BLOCKS.register(
			"red_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.RED));
	public static final DeferredBlock<FuseWireBlock> WHITE_FUSE = BLOCKS.register(
			"white_fuse", id -> new FuseWireBlock(fuseProperties().setId(ResourceKey.create(Registries.BLOCK, id)), FuseWireBlock.Tier.WHITE));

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
	public static final DeferredBlock<WindowCutout> PAPER_CUT = BLOCKS.register(
			"paper_cut", id -> new WindowCutout(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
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
	public static final DeferredBlock<DoorPrintBlock> ZHONG_KUI_PRINT = BLOCKS.register(
			"zhong_kui_print", id -> new DoorPrintBlock(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<DoorPrintBlock> CAISHEN_PRINT = BLOCKS.register(
			"caishen_print", id -> new DoorPrintBlock.Caishen(fuseProperties().dynamicShape().setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<Block> WHOLE_FISH = feast("whole_fish");
	public static final DeferredBlock<Block> POON_CHOI = feast("poon_choi");
	public static final DeferredBlock<Block> RICE_CAKE = feast("rice_cake");
	public static final DeferredBlock<Block> KITCHEN_GOD_ALTAR = BLOCKS.register("kitchen_god_altar",
				id -> new Block(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
						.strength(0.3F)
						.noOcclusion()));
	public static final DeferredBlock<CaishenStatueBlock> CAISHEN_STATUE = BLOCKS.register("caishen_statue", id ->
			new CaishenStatueBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().sound(SoundType.STONE).setId(ResourceKey.create(Registries.BLOCK, id))));
	public static final DeferredBlock<GuzhengStandBlock> GUZHENG_STAND = BLOCKS.register("guzheng_stand", id ->
			new GuzhengStandBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.WOOD).setId(ResourceKey.create(Registries.BLOCK, id))));

	private static DeferredBlock<Block> feast(String name) {
		return BLOCKS.register(name, id -> new FeastBlock(blockProperties(0.3F, SoundType.WOOD)
				.setId(ResourceKey.create(Registries.BLOCK, id)).pushReaction(PushReaction.DESTROY)));
	}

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
}
