package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class SnapCrackerTickEvents {
    private static final Map<ServerLevel, Set<ThrownSnapCracker>> ACTIVE = new IdentityHashMap<>();
    private static final Map<ServerLevel, Set<ThrownSnapCracker>> PENDING = new IdentityHashMap<>();

    private SnapCrackerTickEvents() {}

    public static boolean defer(ServerLevel server, ThrownSnapCracker snapCracker) {
        Set<ThrownSnapCracker> pending = PENDING.get(server);
        if (pending == null) {
            return false;
        }
        EntityMotionEvents.activate(server);
        pending.add(snapCracker);
        return true;
    }

    public static void entityJoined(Level level, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof ThrownSnapCracker snap) {
            ACTIVE.computeIfAbsent(server, ignored -> new LinkedHashSet<>()).add(snap);
            if (PENDING.containsKey(server)) {
                EntityMotionEvents.activate(server);
            }
        }
    }

    public static void entityLeft(Level level, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof ThrownSnapCracker snap) {
            Set<ThrownSnapCracker> active = ACTIVE.get(server);
            if (active != null && active.remove(snap) && active.isEmpty()) {
                ACTIVE.remove(server);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeLevelTick(LevelTickEvent.Pre event) {
        if (event.getLevel() instanceof ServerLevel server) {
            EntityMotionEvents.expireFrame(server);
            PENDING.put(server, new LinkedHashSet<>());
            if (ACTIVE.containsKey(server)) {
                EntityMotionEvents.activate(server);
            }
        }
        BasinHeadLandingEvents.beforeLevelTick(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }
        EntityMotionEvents.finishPassengerMotions(server);
        Set<ThrownSnapCracker> pending = PENDING.remove(server);
        if (pending != null) {
            for (ThrownSnapCracker snap : pending) {
                if (!snap.isRemoved() && snap.level() == server) {
                    snap.tick();
                }
            }
        }
        EntityMotionEvents.finishFreeMotion(server);
        BasinHeadLandingEvents.finishPending(server);
    }

    public static void levelUnloaded(ServerLevel server) {
        ACTIVE.remove(server);
        PENDING.remove(server);
    }
}
