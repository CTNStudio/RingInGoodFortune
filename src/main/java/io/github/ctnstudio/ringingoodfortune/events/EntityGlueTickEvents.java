package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PropRopeSolver;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class EntityGlueTickEvents {
    private static final Map<ServerLevel, Participants> LEVELS = new IdentityHashMap<>();

    private EntityGlueTickEvents() {}

    public static void defer(ServerLevel level, PhysicsPropEntity prop) {
        LEVELS.computeIfAbsent(level, ignored -> new Participants()).pending.add(prop);
    }

    public static boolean afterMotion(ServerLevel level, PhysicsPropEntity prop, Runnable action) {
        Participants participants = LEVELS.get(level);
        if (participants == null || !participants.pending.contains(prop)) {
            return false;
        }
        participants.afterMotion.put(prop, action);
        return true;
    }

    public static boolean isRopeParent(PhysicsPropEntity prop) {
        Participants participants = LEVELS.get(prop.level());
        return participants != null && participants.children.containsKey(prop.getUUID());
    }

    public static void track(ServerLevel level, PhysicsPropEntity prop) {
        if (prop.isAddedToLevel()) {
            register(level, prop);
        }
    }

    private static void register(ServerLevel level, PhysicsPropEntity prop) {
        UUID anchor = prop.ropeAnchorId();
        if (anchor != null) {
            LEVELS.computeIfAbsent(level, ignored -> new Participants()).children
                    .computeIfAbsent(anchor, ignored -> new LinkedHashSet<>()).add(prop.getUUID());
        }
    }

    public static void untrack(ServerLevel level, PhysicsPropEntity prop) {
        Participants participants = LEVELS.get(level);
        if (participants == null) {
            return;
        }
        UUID anchor = prop.ropeAnchorId();
        Set<UUID> children = participants.children.get(anchor);
        if (children != null && children.remove(prop.getUUID()) && children.isEmpty()) {
            participants.children.remove(anchor);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof PhysicsPropEntity prop) {
            register(level, prop);
        }
    }

    @SubscribeEvent
    public static void left(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof PhysicsPropEntity prop) {
            untrack(level, prop);
            Participants participants = LEVELS.get(level);
            if (participants != null) {
                participants.pending.remove(prop);
                participants.afterMotion.remove(prop);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void afterLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            Participants participants = LEVELS.get(level);
            if (participants != null && !participants.pending.isEmpty()) {
                var bodies = new ArrayList<>(participants.pending);
                participants.pending.clear();
                bodies.removeIf(prop -> prop.isRemoved() || prop.level() != level);
                bodies.sort(Comparator.comparing(PhysicsPropEntity::getUUID));
                stepIslands(level, bodies);
                for (PhysicsPropEntity prop : bodies) {
                    EntityMotionEvents.afterEntityTick(prop);
                    Runnable action = participants.afterMotion.remove(prop);
                    if (action != null && !prop.isRemoved()) {
                        action.run();
                    }
                }
            }
        }
    }

    private static void stepIslands(ServerLevel level, List<PhysicsPropEntity> bodies) {
        int[] parents = new int[bodies.size()];
        Map<UUID, Integer> indices = new HashMap<>();
        Map<Long, Integer> cells = new HashMap<>();
        for (int index = 0; index < bodies.size(); index++) {
            PhysicsPropEntity body = bodies.get(index);
            parents[index] = index;
            indices.put(body.getUUID(), index);
            AABB extent = body.getBoundingBox();
            double sweep = PropRopeSolver.MAX_SPEED + extent.getSize();
            AABB area = extent.inflate(sweep);
            for (int cellX = Mth.floor(area.minX / 8); cellX <= Mth.floor(area.maxX / 8); cellX++) {
                for (int cellY = Mth.floor(area.minY / 8); cellY <= Mth.floor(area.maxY / 8); cellY++) {
                    for (int cellZ = Mth.floor(area.minZ / 8); cellZ <= Mth.floor(area.maxZ / 8); cellZ++) {
                        Integer other = cells.putIfAbsent(SectionPos.asLong(cellX, cellY, cellZ), index);
                        if (other != null) {
                            parents[root(parents, index)] = root(parents, other);
                        }
                    }
                }
            }
        }
        for (int index = 0; index < bodies.size(); index++) {
            Integer anchor = indices.get(bodies.get(index).ropeAnchorId());
            if (anchor != null) {
                parents[root(parents, index)] = root(parents, anchor);
            }
        }
        Map<Integer, List<PhysicsPropEntity>> islands = new LinkedHashMap<>();
        for (int index = 0; index < bodies.size(); index++) {
            islands.computeIfAbsent(root(parents, index), ignored -> new ArrayList<>()).add(bodies.get(index));
        }
        for (List<PhysicsPropEntity> island : islands.values()) {
            PropRopeSolver.step(level, island);
        }
    }

    private static int root(int[] parents, int index) {
        while (parents[index] != index) {
            parents[index] = parents[parents[index]];
            index = parents[index];
        }
        return index;
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            LEVELS.remove(level);
        }
    }

    private static final class Participants {
        final Set<PhysicsPropEntity> pending = new LinkedHashSet<>();
        final Map<PhysicsPropEntity, Runnable> afterMotion = new IdentityHashMap<>();
        final Map<UUID, Set<UUID>> children = new HashMap<>();
    }
}
