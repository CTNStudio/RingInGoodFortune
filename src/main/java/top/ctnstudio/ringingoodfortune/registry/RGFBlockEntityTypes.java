package top.ctnstudio.ringingoodfortune.registry;

import top.ctnstudio.ringingoodfortune.common.decoration.FestivalFixture;
import top.ctnstudio.ringingoodfortune.common.decoration.PaperEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.ctnstudio.ringingoodfortune.RingInGoodFortune;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import top.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;
import top.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;

@SuppressWarnings("DataFlowIssue")
public final class RGFBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RingInGoodFortune.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerBlockEntity>> FIRECRACKER =
			BLOCK_ENTITIES.register("firecracker", () ->
					BlockEntityType.Builder.of(FirecrackerBlockEntity::new,
							RGFBlocks.FIRECRACKER.get(),
							RGFBlocks.MATCH_CRACKER.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
			BLOCK_ENTITIES.register("geo_prop", () ->
					BlockEntityType.Builder.of(GeoPropBlockEntity::new,
							RGFBlocks.TWO_STAGE_FIRECRACKER.get(),
							RGFBlocks.FESTIVAL_FIREWORK.get(),
							RGFBlocks.BIG_FIREWORK.get(),
							RGFBlocks.FIRECRACKER_STRING.get(),
							RGFBlocks.EXPLOSIVE_BAMBOO.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
			BLOCK_ENTITIES.register("fuse_wire", () ->
					BlockEntityType.Builder.of(FuseWireBlockEntity::new,
							RGFBlocks.FUSE.get(),
							RGFBlocks.FAST_FUSE.get(),
							RGFBlocks.STRONG_FUSE.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PaperEntity>> PAPER =
			BLOCK_ENTITIES.register("paper", () ->
					BlockEntityType.Builder.of(PaperEntity::new,
							RGFBlocks.FU.get(), RGFBlocks.DIAMOND_PAINTING.get(),
							RGFBlocks.QIN_QIONG_PRINT.get(), RGFBlocks.YUCHI_GONG_PRINT.get(),
							RGFBlocks.VERTICAL_COUPLET.get(),
							RGFBlocks.COUPLET_BANNER.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FestivalFixture.Display>> FESTIVAL_FIXTURE =
			BLOCK_ENTITIES.register("festival_fixture", () ->
					BlockEntityType.Builder.of(FestivalFixture.Display::new,
							RGFBlocks.RED_LANTERN.get(), RGFBlocks.FESTIVAL_LANTERN.get(),
							RGFBlocks.MEDIUM_RED_LANTERN.get(), RGFBlocks.LARGE_RED_LANTERN.get(),
							RGFBlocks.MEDIUM_FESTIVAL_LANTERN.get(), RGFBlocks.LARGE_FESTIVAL_LANTERN.get(),
							RGFBlocks.INCENSE_BURNER.get(),
							RGFBlocks.INCENSE.get()).build(null));
}
