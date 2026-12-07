package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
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
                            ModBlocks.FIRECRACKER.get(), ModBlocks.WATER_FIRECRACKER.get()).build(null));

    private ModBlockEntityTypes() {}

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
