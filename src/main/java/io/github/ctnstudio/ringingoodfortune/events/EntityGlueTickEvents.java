package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class EntityGlueTickEvents {
    private static final Map<ServerLevel, Set<PhysicsPropEntity>> PENDING = new IdentityHashMap<>();

    private EntityGlueTickEvents() {}

    public static void defer(ServerLevel level, PhysicsPropEntity prop) {
        PENDING.computeIfAbsent(level, ignored -> new LinkedHashSet<>()).add(prop);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            Set<PhysicsPropEntity> pending = PENDING.remove(level);
            if (pending != null) {
                for (PhysicsPropEntity prop : pending) {
                    prop.finishEntityGlueTick(level);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            PENDING.remove(level);
        }
    }
}
