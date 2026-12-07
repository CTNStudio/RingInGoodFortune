package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.mixin.entity.ServerPlayerTeleportSequenceAccessor;
import io.github.ctnstudio.ringingoodfortune.util.entity.BasinHeadLandingUtil;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public final class BasinHeadLandingEvents {
    private static final Map<ServerLevel, LevelSample> SAMPLES = new IdentityHashMap<>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeLevelTick(LevelTickEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }

        LevelSample sample = new LevelSample();
        for (ServerPlayer player : server.players()) {
            sample.heads.put(player, new HeadSample(player));
        }
        SAMPLES.put(server, sample);
    }

    public static boolean queue(ServerLevel server, AABB start, AABB end, Consumer<List<ServerPlayer>> resolve) {
        LevelSample sample = SAMPLES.get(server);
        if (sample == null || sample.heads.isEmpty()) {
            return false;
        }

        sample.landings.add(new Landing(start, end, resolve));
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel server)) {
            return;
        }

        LevelSample sample = SAMPLES.remove(server);
        if (sample == null || sample.landings.isEmpty()) {
            return;
        }

        Map<ServerPlayer, AABB> endHeads = new IdentityHashMap<>();
        for (ServerPlayer player : server.players()) {
            HeadSample head = sample.heads.get(player);
            if (head != null && head.teleportSequence == teleportSequence(player)) {
                endHeads.put(player, player.getBoundingBox());
            }
        }

        for (Landing landing : sample.landings) {
            List<ServerPlayer> candidates = new ArrayList<>();
            for (ServerPlayer player : server.players()) {
                AABB endHead = endHeads.get(player);
                HeadSample head = sample.heads.get(player);
                if (endHead != null && head != null && head.teleportSequence == teleportSequence(player)
                        && BasinHeadLandingUtil.crossesHeadFromAbove(landing.start, landing.end, head.box, endHead)) {
                    candidates.add(player);
                }
            }
            landing.resolve.accept(candidates);
        }
    }

    private static int teleportSequence(ServerPlayer player) {
        return ((ServerPlayerTeleportSequenceAccessor) player.connection).ringInGoodFortune$getTeleportSequence();
    }

    private static final class LevelSample {
        private final Map<ServerPlayer, HeadSample> heads = new IdentityHashMap<>();
        private final List<Landing> landings = new ArrayList<>();
    }

    private static final class HeadSample {
        private final AABB box;
        private final int teleportSequence;

        private HeadSample(ServerPlayer player) {
            this.box = player.getBoundingBox();
            this.teleportSequence = teleportSequence(player);
        }
    }

    private static final class Landing {
        private final AABB start;
        private final AABB end;
        private final Consumer<List<ServerPlayer>> resolve;

        private Landing(AABB start, AABB end, Consumer<List<ServerPlayer>> resolve) {
            this.start = start;
            this.end = end;
            this.resolve = resolve;
        }
    }
}
