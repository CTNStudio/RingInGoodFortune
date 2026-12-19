package top.ctnstudio.yearecho.registry;

import top.ctnstudio.yearecho.common.decoration.FestivalFixture;
import top.ctnstudio.yearecho.common.decoration.PaperEntity;
import top.ctnstudio.yearecho.common.gameplay.granular.GrainCell;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.yearecho.common.blockentity.geo.GeoPropBlockEntity;

@SuppressWarnings("DataFlowIssue")
public final class YearEchoBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, YearEcho.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerBlockEntity>> FIRECRACKER_NORMAL =
			BLOCK_ENTITIES.register("firecracker_normal", () ->
					BlockEntityType.Builder.of(FirecrackerBlockEntity::new,
							YearEchoBlocks.FIRECRACKER_NORMAL.get(),
							YearEchoBlocks.FIRECRACKER_MATCH.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
			BLOCK_ENTITIES.register("geo_prop", () ->
					BlockEntityType.Builder.of(GeoPropBlockEntity::new,
							YearEchoBlocks.FIRECRACKER_TWO_STAGE.get(),
							YearEchoBlocks.FIREWORK_TUBE_NORMAL.get(),
							YearEchoBlocks.FIREWORK_TUBE_LARGE.get(),
							YearEchoBlocks.FIRECRACKER_CHAIN.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
			BLOCK_ENTITIES.register("fuse_wire", () ->
					BlockEntityType.Builder.of(FuseWireBlockEntity::new,
							YearEchoBlocks.GREEN_FUSE.get(),
							YearEchoBlocks.YELLOW_FUSE.get(),
							YearEchoBlocks.RED_FUSE.get(),
							YearEchoBlocks.WHITE_FUSE.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrainCell>> GRAIN_CELL =
			BLOCK_ENTITIES.register("grain_cell", () -> BlockEntityType.Builder.of(GrainCell::new, YearEchoBlocks.DUSTPAN.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PaperEntity>> PAPER =
			BLOCK_ENTITIES.register("paper", () ->
					BlockEntityType.Builder.of(PaperEntity::new,
							YearEchoBlocks.FU.get(), YearEchoBlocks.DIAMOND_PAINTING.get(),
							YearEchoBlocks.QIN_QIONG_PRINT.get(), YearEchoBlocks.YUCHI_GONG_PRINT.get(),
							YearEchoBlocks.ZHONG_KUI_PRINT.get(), YearEchoBlocks.CAISHEN_PRINT.get(),
							YearEchoBlocks.VERTICAL_COUPLET.get(),
							YearEchoBlocks.COUPLET_BANNER.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FestivalFixture.Display>> FESTIVAL_FIXTURE =
			BLOCK_ENTITIES.register("festival_fixture", () ->
					BlockEntityType.Builder.of(FestivalFixture.Display::new,
							YearEchoBlocks.RED_LANTERN.get(), YearEchoBlocks.FESTIVAL_LANTERN.get(),
							YearEchoBlocks.MEDIUM_RED_LANTERN.get(), YearEchoBlocks.LARGE_RED_LANTERN.get(),
							YearEchoBlocks.MEDIUM_FESTIVAL_LANTERN.get(), YearEchoBlocks.LARGE_FESTIVAL_LANTERN.get(),
							YearEchoBlocks.INCENSE_BURNER.get(),
							YearEchoBlocks.INCENSE.get()).build(null));
}
