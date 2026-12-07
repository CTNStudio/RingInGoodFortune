package io.github.ctnstudio.ringingoodfortune.registry;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntityTypes {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, RingInGoodFortune.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownFirecracker>> THROWN_FIRECRACKER =
            ENTITIES.register("firecracker", id -> EntityType.Builder.<ThrownFirecracker>of(ThrownFirecracker::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(3)
                    .build(id.toString()));

    private ModEntityTypes() {}

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }
}
