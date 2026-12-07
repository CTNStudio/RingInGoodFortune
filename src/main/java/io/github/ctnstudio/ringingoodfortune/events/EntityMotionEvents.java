package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.mixin.entity.ServerPlayerTeleportSequenceAccessor;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.LongConsumer;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class EntityMotionEvents {
    private static final int MAX_SECTIONS = 64;
    private static final Map<ServerLevel, Frame> FRAMES = new IdentityHashMap<>();

    private EntityMotionEvents() {}

    public static void activate(ServerLevel server) {
        if (frame(server) == null) {
            FRAMES.put(server, new Frame(server.getServer().getTickCount()));
        }
    }

    public static List<Entity> movingThrough(ServerLevel server, AABB bounds) {
        Frame frame = frame(server);
        if (frame == null) {
            return List.of();
        }
        SectionRange sections = new SectionRange(bounds);
        var candidates = new LinkedHashSet<Entity>();
        if (sections.isBounded()) {
            sections.forEach(key -> {
                List<Entity> occupants = frame.sections.get(key);
                if (occupants != null) {
                    candidates.addAll(occupants);
                }
            });
            candidates.addAll(frame.largeMotions);
        } else {
            candidates.addAll(frame.motions.keySet());
        }
        candidates.removeIf(entity -> {
            Motion motion = frame.motions.get(entity);
            return motion == null || entity.isRemoved() || entity.level() != server || !motion.bounds.intersects(bounds);
        });
        return List.copyOf(candidates);
    }

    public static @Nullable OrientedBox startBox(ServerLevel server, Entity entity, OrientedBox current) {
        Frame frame = frame(server);
        Motion motion = frame == null ? null : frame.motions.get(entity);
        return motion != null && motion.start.isContinuous(entity) && samePose(motion.end, current)
                && motion.start.box.halfExtents().distanceToSqr(current.halfExtents()) <= 1.0E-14
                ? motion.start.box : null;
    }

    public static boolean isDiscontinuous(ServerLevel server, Entity entity) {
        Frame frame = frame(server);
        Sample sample = frame == null ? null : frame.starts.get(entity);
        return entity.level() != server || (sample != null && !sample.isContinuous(entity));
    }

    public static void expireFrame(ServerLevel server) {
        if (frame(server) == null) {
            FRAMES.remove(server);
        }
    }

    public static void levelUnloaded(ServerLevel server) {
        FRAMES.remove(server);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void beforeEntityTick(EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        if (entity.level() instanceof ServerLevel server && !entity.isRemoved()
                && (!event.isCanceled() || entity.isPassenger())) {
            Frame frame = frame(server);
            if (frame != null) {
                Sample start = new Sample(entity);
                frame.starts.put(entity, start);
                if (entity.isPassenger()) {
                    frame.passengers.putIfAbsent(entity, start);
                }
            }
        }
    }

    public static void afterEntityTick(Entity entity) {
        if (!(entity.level() instanceof ServerLevel server)) {
            return;
        }
        Frame frame = frame(server);
        Sample start = frame == null ? null : frame.starts.get(entity);
        if (frame == null || start == null) {
            return;
        }
        if (entity.isPassenger() || frame.passengers.containsKey(entity)) {
            frame.passengers.putIfAbsent(entity, start);
            return;
        }
        recordMotion(server, frame, entity, start);
    }

    public static void finishPassengerMotions(ServerLevel server) {
        Frame frame = frame(server);
        if (frame != null) {
            frame.passengers.forEach((entity, start) -> recordMotion(server, frame, entity, start));
            frame.passengers.clear();
        }
    }

    private static void recordMotion(ServerLevel server, Frame frame, Entity entity, Sample start) {
        if (entity.isRemoved() || entity.level() != server || !start.isContinuous(entity)) {
            return;
        }
        OrientedBox end = EntityContactBoxes.at(entity);
        if (samePose(start.box, end) || start.box.halfExtents().distanceToSqr(end.halfExtents()) > 1.0E-14) {
            return;
        }
        AABB bounds = sweptBounds(start.box, end);
        frame.motions.put(entity, new Motion(start, end, bounds));
        var sections = new SectionRange(bounds);
        if (sections.isBounded()) {
            sections.forEach(key -> {
                List<Entity> occupants = frame.sections.get(key);
                if (occupants == null) {
                    occupants = new ArrayList<>();
                    frame.sections.put(key, occupants);
                }
                occupants.add(entity);
            });
        } else {
            frame.largeMotions.add(entity);
        }
    }

    private static AABB sweptBounds(OrientedBox start, OrientedBox end) {
        double radius = Math.max(start.halfExtents().length(), end.halfExtents().length());
        return new AABB(start.center(), end.center()).inflate(radius + 1.0E-7);
    }

    private static @Nullable Frame frame(ServerLevel server) {
        Frame frame = FRAMES.get(server);
        return frame != null && frame.tick == server.getServer().getTickCount() ? frame : null;
    }

    private static boolean samePose(OrientedBox first, OrientedBox second) {
        return first.center().equals(second.center())
                && first.axisX().equals(second.axisX())
                && first.axisY().equals(second.axisY())
                && first.axisZ().equals(second.axisZ());
    }

    private static int teleportSequence(ServerPlayer player) {
        return player.connection == null ? -1
                : ((ServerPlayerTeleportSequenceAccessor) player.connection).ringInGoodFortune$getTeleportSequence();
    }

    private static final class Frame {
        private final int tick;
        private final Map<Entity, Sample> starts = new IdentityHashMap<>();
        private final Map<Entity, Sample> passengers = new IdentityHashMap<>();
        private final Map<Entity, Motion> motions = new IdentityHashMap<>();
        private final Long2ObjectOpenHashMap<List<Entity>> sections = new Long2ObjectOpenHashMap<>();
        private final List<Entity> largeMotions = new ArrayList<>();

        private Frame(int tick) {
            this.tick = tick;
        }
    }

    private static final class Sample {
        private final OrientedBox box;
        private final Vec3 position;
        private final int teleport;

        private Sample(Entity entity) {
            this.box = EntityContactBoxes.at(entity);
            this.position = entity.position();
            this.teleport = entity instanceof ServerPlayer player ? teleportSequence(player) : 0;
        }

        private boolean isContinuous(Entity entity) {
            return entity instanceof ServerPlayer player ? teleport == teleportSequence(player)
                    : position.equals(entity.position())
                    || (position.x == entity.xo && position.y == entity.yo && position.z == entity.zo);
        }
    }

    private static final class Motion {
        private final Sample start;
        private final OrientedBox end;
        private final AABB bounds;

        private Motion(Sample start, OrientedBox end, AABB bounds) {
            this.start = start;
            this.end = end;
            this.bounds = bounds;
        }
    }

    private static final class SectionRange {
        private final int minX;
        private final int minY;
        private final int minZ;
        private final int maxX;
        private final int maxY;
        private final int maxZ;

        private SectionRange(AABB bounds) {
            minX = SectionPos.blockToSectionCoord(bounds.minX);
            minY = SectionPos.blockToSectionCoord(bounds.minY);
            minZ = SectionPos.blockToSectionCoord(bounds.minZ);
            maxX = SectionPos.blockToSectionCoord(bounds.maxX);
            maxY = SectionPos.blockToSectionCoord(bounds.maxY);
            maxZ = SectionPos.blockToSectionCoord(bounds.maxZ);
        }

        private boolean isBounded() {
            long width = (long) maxX - minX + 1;
            long height = (long) maxY - minY + 1;
            long depth = (long) maxZ - minZ + 1;
            return width <= MAX_SECTIONS && height <= MAX_SECTIONS && depth <= MAX_SECTIONS
                    && width * height * depth <= MAX_SECTIONS;
        }

        private void forEach(LongConsumer consumer) {
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        consumer.accept(SectionPos.asLong(x, y, z));
                    }
                }
            }
        }
    }
}
