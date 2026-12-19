package top.ctnstudio.yearecho.registry;

import top.ctnstudio.yearecho.common.gameplay.granular.GrainCell;
import top.ctnstudio.yearecho.common.decoration.FestivalFixture;
import top.ctnstudio.yearecho.common.decoration.PaperEntity;
import top.ctnstudio.yearecho.YearEcho;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.yearecho.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.yearecho.common.blockentity.geo.GeoPropBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("DataFlowIssue")
public final class ModBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, YearEcho.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrainCell>> GRAIN_CELL =
			BLOCK_ENTITIES.register("grain_cell", () -> new BlockEntityType<>(GrainCell::new, ModBlocks.DUSTPAN.get()));
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerBlockEntity>> FIRECRACKER_NORMAL =
			BLOCK_ENTITIES.register("firecracker_normal", () ->
					new BlockEntityType<>(FirecrackerBlockEntity::new,
							ModBlocks.FIRECRACKER_NORMAL.get(),
							ModBlocks.FIRECRACKER_MATCH.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
			BLOCK_ENTITIES.register("geo_prop", () ->
					new BlockEntityType<>(GeoPropBlockEntity::new,
							ModBlocks.FIRECRACKER_TWO_STAGE.get(),
							ModBlocks.FIREWORK_TUBE_NORMAL.get(),
							ModBlocks.FIREWORK_TUBE_LARGE.get(),
							ModBlocks.FIRECRACKER_CHAIN.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
			BLOCK_ENTITIES.register("fuse_wire", () ->
					new BlockEntityType<>(FuseWireBlockEntity::new,
							ModBlocks.GREEN_FUSE.get(),
							ModBlocks.YELLOW_FUSE.get(),
							ModBlocks.RED_FUSE.get(),
							ModBlocks.WHITE_FUSE.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PaperEntity>> PAPER =
			BLOCK_ENTITIES.register("paper", () ->
					new BlockEntityType<>(PaperEntity::new,
							ModBlocks.FU.get(), ModBlocks.DIAMOND_PAINTING.get(),
							ModBlocks.QIN_QIONG_PRINT.get(), ModBlocks.YUCHI_GONG_PRINT.get(),
							ModBlocks.ZHONG_KUI_PRINT.get(), ModBlocks.CAISHEN_PRINT.get(),
							ModBlocks.VERTICAL_COUPLET.get(),
							ModBlocks.COUPLET_BANNER.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FestivalFixture.Display>> FESTIVAL_FIXTURE =
			BLOCK_ENTITIES.register("festival_fixture", () ->
					new BlockEntityType<>(FestivalFixture.Display::new,
							ModBlocks.RED_LANTERN.get(), ModBlocks.FESTIVAL_LANTERN.get(),
							ModBlocks.MEDIUM_RED_LANTERN.get(), ModBlocks.LARGE_RED_LANTERN.get(),
							ModBlocks.MEDIUM_FESTIVAL_LANTERN.get(), ModBlocks.LARGE_FESTIVAL_LANTERN.get(),
							ModBlocks.INCENSE_BURNER.get(),
							ModBlocks.INCENSE.get()));
}
