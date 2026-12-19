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
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.block.firecracker.BigRedCrackerBlock;
import top.ctnstudio.yearecho.common.block.firecracker.FirecrackerBlock;
import top.ctnstudio.yearecho.common.block.festival.FeastBlock;
import top.ctnstudio.yearecho.common.block.firecracker.FuseWireBlock;
import top.ctnstudio.yearecho.common.block.firework.LargeFireworkTubeBlock;
import top.ctnstudio.yearecho.common.block.firework.FireworkTubeBlock;
import top.ctnstudio.yearecho.common.block.firework.FirecrackerChainBlock;
import top.ctnstudio.yearecho.common.block.firework.TwoStageFirecrackerBlock;

public final class ModBlocks {
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, YearEcho.MOD_ID);

	public static final RegistryObject<GrainBlock> DUSTPAN = BLOCKS.register("dustpan", () ->
			new GrainBlock(blockProperties(.6f, SoundType.WOOD).noCollission().pushReaction(PushReaction.BLOCK)));
	public static final RegistryObject<TrashBinBlock> TRASH_BIN = BLOCKS.register("trash_bin", () ->
			new TrashBinBlock(blockProperties(1.5f, SoundType.METAL).pushReaction(PushReaction.BLOCK)));
	public static final RegistryObject<FirecrackerBlock> FIRECRACKER_NORMAL = BLOCKS.register(
			"firecracker_normal", () -> new FirecrackerBlock(bambooProperties(0.2F)));
	public static final RegistryObject<FirecrackerBlock> FIRECRACKER_MATCH = BLOCKS.register(
			"firecracker_match", () -> new FirecrackerBlock(bambooProperties(0.2F)));

	public static final RegistryObject<TwoStageFirecrackerBlock> FIRECRACKER_TWO_STAGE = BLOCKS.register(
			"firecracker_two_stage", () -> new TwoStageFirecrackerBlock(bambooProperties(0.25F)));

	public static final RegistryObject<ShowBlock> FIREWORK_RACK = BLOCKS.register(
			"firework_rack", () -> new ShowBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.WOOD)));
	public static final RegistryObject<ShowBlock> FIREWORK_WORKBENCH = BLOCKS.register(
			"firework_workbench", () -> new ShowBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.WOOD)));
	public static final RegistryObject<FireworkTubeBlock> FIREWORK_TUBE_NORMAL = BLOCKS.register(
			"firework_tube_normal", () -> new FireworkTubeBlock(bambooProperties(0.3F)));

	public static final RegistryObject<LargeFireworkTubeBlock> FIREWORK_TUBE_LARGE = BLOCKS.register(
			"firework_tube_large", () -> new LargeFireworkTubeBlock(bambooProperties(0.5F)));

	public static final RegistryObject<FirecrackerChainBlock> FIRECRACKER_CHAIN = BLOCKS.register(
			"firecracker_chain", () -> new FirecrackerChainBlock(
					bambooProperties(0.25F)));


	public static final RegistryObject<FuseWireBlock> GREEN_FUSE = BLOCKS.register(
			"green_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.GREEN));
	public static final RegistryObject<FuseWireBlock> YELLOW_FUSE = BLOCKS.register(
			"yellow_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.YELLOW));
	public static final RegistryObject<FuseWireBlock> RED_FUSE = BLOCKS.register(
			"red_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.RED));
	public static final RegistryObject<FuseWireBlock> WHITE_FUSE = BLOCKS.register(
			"white_fuse", () -> new FuseWireBlock(fuseProperties(), FuseWireBlock.Tier.WHITE));

	public static final RegistryObject<FestivalFixture.Lantern> RED_LANTERN = BLOCKS.register(
			"red_lantern", () -> new FestivalFixture.Lantern(fuseProperties()
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<FestivalFixture.Lantern> FESTIVAL_LANTERN = BLOCKS.register(
			"festival_lantern", () -> new FestivalFixture.Lantern(fuseProperties()
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<ClusterLantern.Medium> MEDIUM_RED_LANTERN = BLOCKS.register(
			"medium_red_lantern", () -> new ClusterLantern.Medium(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<ClusterLantern.Large> LARGE_RED_LANTERN = BLOCKS.register(
			"large_red_lantern", () -> new ClusterLantern.Large(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<ClusterLantern.Medium> MEDIUM_FESTIVAL_LANTERN = BLOCKS.register(
			"medium_festival_lantern", () -> new ClusterLantern.Medium(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<ClusterLantern.Large> LARGE_FESTIVAL_LANTERN = BLOCKS.register(
			"large_festival_lantern", () -> new ClusterLantern.Large(fuseProperties().pushReaction(PushReaction.BLOCK)
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<FestivalFixture.Burner> INCENSE_BURNER = BLOCKS.register(
			"incense_burner", () -> new FestivalFixture.Burner(blockProperties(0.5F, SoundType.STONE)
					.lightLevel(FestivalFixture::light)));
	public static final RegistryObject<FestivalFixture.Stick> INCENSE = BLOCKS.register(
			"incense", () -> new FestivalFixture.Stick(fuseProperties()
					.lightLevel(FestivalFixture::light)));

	public static final RegistryObject<Block> FIRECRACKER_BIG_RED = BLOCKS.register(
			"firecracker_big_red", () -> new BigRedCrackerBlock(BlockBehaviour.Properties.of()
					.strength(0.3F).noOcclusion()));
	public static final RegistryObject<WindowCutout> PAPER_CUT = BLOCKS.register(
			"paper_cut", () -> new WindowCutout(fuseProperties().dynamicShape()));
	public static final RegistryObject<PaperBlock> VERTICAL_COUPLET = BLOCKS.register(
			"vertical_couplet", () -> new PaperBlock.Strip(fuseProperties().dynamicShape()));
	public static final RegistryObject<PaperBlock> COUPLET_BANNER = BLOCKS.register(
			"couplet_banner", () -> new PaperBlock.Strip(fuseProperties().dynamicShape()));
	public static final RegistryObject<PaperBlock> FU = BLOCKS.register(
			"fu", () -> new PaperBlock(fuseProperties().dynamicShape()));
	public static final RegistryObject<PaperBlock> DIAMOND_PAINTING = BLOCKS.register(
			"diamond_painting", () -> new PaperBlock(fuseProperties().dynamicShape()));
	public static final RegistryObject<DoorPrintBlock> QIN_QIONG_PRINT = BLOCKS.register(
			"qin_qiong_print", () -> new DoorPrintBlock(fuseProperties().dynamicShape()));
	public static final RegistryObject<DoorPrintBlock> YUCHI_GONG_PRINT = BLOCKS.register(
			"yuchi_gong_print", () -> new DoorPrintBlock(fuseProperties().dynamicShape()));
	public static final RegistryObject<DoorPrintBlock> ZHONG_KUI_PRINT = BLOCKS.register(
			"zhong_kui_print", () -> new DoorPrintBlock(fuseProperties().dynamicShape()));
	public static final RegistryObject<DoorPrintBlock> CAISHEN_PRINT = BLOCKS.register(
			"caishen_print", () -> new DoorPrintBlock.Caishen(fuseProperties().dynamicShape()));
	public static final RegistryObject<Block> WHOLE_FISH = feast("whole_fish");
	public static final RegistryObject<Block> POON_CHOI = feast("poon_choi");
	public static final RegistryObject<Block> RICE_CAKE = feast("rice_cake");
	public static final RegistryObject<Block> KITCHEN_GOD_ALTAR = BLOCKS.register("kitchen_god_altar",
				() -> new Block(BlockBehaviour.Properties.of()
						.strength(0.3F)
						.noOcclusion()));
	public static final RegistryObject<CaishenStatueBlock> CAISHEN_STATUE = BLOCKS.register("caishen_statue", () ->
			new CaishenStatueBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion().sound(SoundType.STONE)));
	public static final RegistryObject<GuzhengStandBlock> GUZHENG_STAND = BLOCKS.register("guzheng_stand", () ->
			new GuzhengStandBlock(BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.WOOD)));

	private static RegistryObject<Block> feast(String name) {
		return BLOCKS.register(name, () -> new FeastBlock(blockProperties(0.3F, SoundType.WOOD)
				.pushReaction(PushReaction.DESTROY)));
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
				.noCollission()
				.instabreak()
				.sound(SoundType.WOOL)
				.noOcclusion();
	}
}
