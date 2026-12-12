package top.ctnstudio.ringingoodfortune.registry;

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
							RGFBlocks.WATER_FIRECRACKER.get(),
							RGFBlocks.MATCH_CRACKER.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
			BLOCK_ENTITIES.register("geo_prop", () ->
					BlockEntityType.Builder.of(GeoPropBlockEntity::new,
							RGFBlocks.TWO_STAGE_FIRECRACKER.get(),
							RGFBlocks.FESTIVAL_FIREWORK.get(),
							RGFBlocks.BIG_FIREWORK.get(),
							RGFBlocks.LIGHTER.get(),
							RGFBlocks.FIRECRACKER_STRING.get(),
							RGFBlocks.EXPLOSIVE_BAMBOO.get()).build(null));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
			BLOCK_ENTITIES.register("fuse_wire", () ->
					BlockEntityType.Builder.of(FuseWireBlockEntity::new,
							RGFBlocks.FUSE.get(),
							RGFBlocks.FAST_FUSE.get(),
							RGFBlocks.STRONG_FUSE.get()).build(null));
}
