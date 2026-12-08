package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FuseWireBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntityTypes {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirecrackerBlockEntity>> FIRECRACKER =
            BLOCK_ENTITIES.register("firecracker", () ->
                    BlockEntityType.Builder.of(FirecrackerBlockEntity::new,
                            ModBlocks.FIRECRACKER.get(),
                            ModBlocks.WATER_FIRECRACKER.get(),
                            ModBlocks.MATCH_CRACKER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeoPropBlockEntity>> GEO_PROP =
            BLOCK_ENTITIES.register("geo_prop", () ->
                    BlockEntityType.Builder.of(GeoPropBlockEntity::new,
                            ModBlocks.TWO_STAGE_FIRECRACKER.get(),
                            ModBlocks.FESTIVAL_FIREWORK.get(),
                            ModBlocks.BIG_FIREWORK.get(),
                            ModBlocks.LIGHTER.get(),
                            ModBlocks.FIRECRACKER_STRING.get(),
                            ModBlocks.EXPLOSIVE_BAMBOO.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuseWireBlockEntity>> FUSE_WIRE =
            BLOCK_ENTITIES.register("fuse_wire", () ->
                    BlockEntityType.Builder.of(FuseWireBlockEntity::new,
                            ModBlocks.FUSE.get(),
                            ModBlocks.FAST_FUSE.get(),
                            ModBlocks.STRONG_FUSE.get()).build(null));

    private ModBlockEntityTypes() {}

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
