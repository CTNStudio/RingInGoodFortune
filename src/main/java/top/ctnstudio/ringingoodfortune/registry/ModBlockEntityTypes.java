package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperEntity;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@SuppressWarnings("DataFlowIssue")
public final class ModBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerBlockEntity>> FIRECRACKER =
			BLOCK_ENTITIES.register("firecracker", () ->
					new BlockEntityType<>(FirecrackerBlockEntity::new,
							ModBlocks.FIRECRACKER.get(),
							ModBlocks.MATCH_CRACKER.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
			BLOCK_ENTITIES.register("geo_prop", () ->
					new BlockEntityType<>(GeoPropBlockEntity::new,
							ModBlocks.TWO_STAGE_FIRECRACKER.get(),
							ModBlocks.FESTIVAL_FIREWORK.get(),
							ModBlocks.BIG_FIREWORK.get(),
							ModBlocks.FIRECRACKER_STRING.get(),
							ModBlocks.EXPLOSIVE_BAMBOO.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
			BLOCK_ENTITIES.register("fuse_wire", () ->
					new BlockEntityType<>(FuseWireBlockEntity::new,
							ModBlocks.FUSE.get(),
							ModBlocks.FAST_FUSE.get(),
							ModBlocks.STRONG_FUSE.get()));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PaperEntity>> PAPER =
			BLOCK_ENTITIES.register("paper", () ->
					new BlockEntityType<>(PaperEntity::new,
							ModBlocks.FU.get(), ModBlocks.DIAMOND_PAINTING.get(),
							ModBlocks.QIN_QIONG_PRINT.get(), ModBlocks.YUCHI_GONG_PRINT.get(),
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
