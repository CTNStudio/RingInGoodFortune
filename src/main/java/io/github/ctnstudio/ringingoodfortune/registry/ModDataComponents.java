package io.github.ctnstudio.ringingoodfortune.registry;

import com.mojang.serialization.Codec;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FuseState>> FUSE =
            COMPONENTS.registerComponentType("fuse", builder -> builder
                    .persistent(FuseState.CODEC)
                    .networkSynchronized(FuseState.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HONEYCOMB_WATERPROOF =
            COMPONENTS.registerComponentType("honeycomb_waterproof", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    private ModDataComponents() {}

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }
}
