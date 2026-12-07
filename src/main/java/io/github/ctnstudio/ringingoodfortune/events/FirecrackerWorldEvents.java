package io.github.ctnstudio.ringingoodfortune.events;

import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID)
public class FirecrackerWorldEvents {
    @SubscribeEvent
    public static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
            FirecrackerScheduler.chunkLoaded(level, chunk.getPos());
        }
    }

    @SubscribeEvent
    public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            FirecrackerScheduler.chunkUnloaded(level, event.getChunk().getPos());
        }
    }

    @SubscribeEvent
    public static void itemJoined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ItemEntity item) {
            FirecrackerScheduler.itemJoined(level, item);
        }
    }

    public static void itemTicked(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity item && item.level() instanceof ServerLevel level) {
            FirecrackerScheduler.itemTicked(level, item);
        }
    }

    @SubscribeEvent
    public static void levelUnloaded(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            FirecrackerScheduler.levelUnloaded(level);
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        FirecrackerScheduler.serverStopped(event.getServer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void serverTick(ServerTickEvent.Post event) {
        FirecrackerScheduler.serverTick(event.getServer());
    }

    @EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, value = Dist.DEDICATED_SERVER)
    public static class DedicatedServer {
        @SubscribeEvent
        public static void entityTick(EntityTickEvent.Post event) {
            itemTicked(event);
        }
    }
}
