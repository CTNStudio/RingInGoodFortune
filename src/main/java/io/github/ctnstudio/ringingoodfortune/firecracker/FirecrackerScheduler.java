package io.github.ctnstudio.ringingoodfortune.firecracker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import io.github.ctnstudio.ringingoodfortune.RingInGoodFortune;

@EventBusSubscriber(modid = RingInGoodFortune.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class FirecrackerScheduler {
    private static final Map<ServerLevel, LevelState> LEVELS = new HashMap<>();

    public static void queue(ServerLevel level, Runnable recheckAndConsume) {
        onServerThread(level, () -> state(level).callbacks.add(recheckAndConsume));
    }

    public static void watchPlaced(ServerLevel level, BlockPos pos, long deadline) {
        BlockPos position = pos.immutable();
        onServerThread(level, () -> state(level).placedDeadlines.put(position, deadline));
    }

    public static void containerChanged(ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity) {
        if (isSupported(blockEntity)) {
            state(level).dirtyContainers.add(pos.immutable());
        }
    }

    @SubscribeEvent
    public static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
            ChunkPos pos = chunk.getPos();
            onServerThread(level, () -> state(level).loadedChunks.add(pos));
        }
    }

    @SubscribeEvent
    public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        ChunkPos chunk = event.getChunk().getPos();
        onServerThread(level, () -> removeChunk(level, chunk));
    }

    @SubscribeEvent
    public static void itemJoined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ItemEntity item
                && fuse(item.getItem()) != null) {
            UUID id = item.getUUID();
            onServerThread(level, () -> state(level).drops.add(id));
        }
    }

    @SubscribeEvent
    public static void itemTicked(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity item && item.level() instanceof ServerLevel level
                && !item.isRemoved() && fuse(item.getItem()) != null) {
            state(level).drops.add(item.getUUID());
        }
    }

    @SubscribeEvent
    public static void levelUnloaded(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            LEVELS.remove(level);
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        LEVELS.keySet().removeIf(level -> level.getServer() == event.getServer());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void serverTick(ServerTickEvent.Post event) {
        Set<UUID> consumed = new HashSet<>();
        List<Runnable> bursts = new ArrayList<>();
        List<Runnable> callbacks = new ArrayList<>();

        for (ServerLevel level : event.getServer().getAllLevels()) {
            LevelState state = state(level);
            long now = FuseState.now(level);
            wakePlaced(level, state, now);
            callbacks.addAll(state.callbacks);
            state.callbacks.clear();

            for (ServerPlayer player : level.players()) {
                consumePlayer(level, player, now, consumed, bursts);
            }

            consumeDrops(level, state, now, consumed, bursts);
            consumeContainers(level, state, now, consumed, bursts);
        }

        bursts.forEach(Runnable::run);
        callbacks.forEach(Runnable::run);
    }

    private static void wakePlaced(ServerLevel level, LevelState state, long now) {
        List<BlockPos> due = new ArrayList<>();
        state.placedDeadlines.forEach((pos, deadline) -> {
            if (deadline <= now) {
                due.add(pos);
            }
        });

        for (BlockPos pos : due) {
            state.placedDeadlines.remove(pos);
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk != null && chunk.getBlockEntities().get(pos) instanceof FirecrackerBlockEntity firecracker
                    && !firecracker.isRemoved()) {
                firecracker.wake(level);
            }
        }
    }

    private static void consumePlayer(ServerLevel level, ServerPlayer player, long now, Set<UUID> consumed,
                                      List<Runnable> bursts) {
        if (!player.isAlive()) {
            return;
        }

        Vec3 pos = player.position();
        Inventory inventory = player.getInventory();
        AbstractContainerMenu menu = player.containerMenu;
        boolean changed = false;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack held = inventory.getItem(slot);
            if (!(held.getItem() instanceof FirecrackerItem)) {
                continue;
            }
            int index = slot;
            changed |= consume(held, now, consumed, stack -> inventory.setItem(index, stack),
                    fuse -> bursts.add(() -> FirecrackerExplosion.burst(level, pos, null, fuse.owner())));
        }

        changed |= consume(menu.getCarried(), now, consumed, menu::setCarried,
                fuse -> bursts.add(() -> FirecrackerExplosion.burst(level, pos, null, fuse.owner())));

        if (changed) {
            inventory.setChanged();
            menu.broadcastChanges();
        }
    }

    private static void consumeDrops(ServerLevel level, LevelState state, long now, Set<UUID> consumed,
                                     List<Runnable> bursts) {
        for (UUID id : List.copyOf(state.drops)) {
            if (!(level.getEntity(id) instanceof ItemEntity item) || item.isRemoved() || fuse(item.getItem()) == null) {
                state.drops.remove(id);
                continue;
            }

            Vec3 pos = item.position();
            if (consume(item.getItem(), now, consumed, stack -> replaceDrop(item, stack),
                    fuse -> bursts.add(() -> FirecrackerExplosion.burst(level, pos, item, fuse.owner())))) {
                state.drops.remove(id);
            }
        }
    }

    private static void replaceDrop(ItemEntity item, ItemStack stack) {
        if (stack.isEmpty()) {
            item.discard();
        } else {
            item.setItem(stack);
        }
    }

    private static void consumeContainers(ServerLevel level, LevelState state, long now, Set<UUID> consumed,
                                          List<Runnable> bursts) {
        Set<BlockPos> candidates = new HashSet<>(state.dirtyContainers);
        state.dirtyContainers.clear();
        addRestoredContainers(level, state, candidates);

        state.deadlines.forEach((pos, deadline) -> {
            if (deadline <= now) {
                candidates.add(pos);
            }
        });

        for (BlockPos pos : candidates) {
            state.deadlines.remove(pos);
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null || !(chunk.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container)
                    || container.isRemoved() || !isSupported(container) || container.getLootTable() != null) {
                continue;
            }

            scanContainer(level, state, container, now, consumed, bursts);
        }
    }

    private static void addRestoredContainers(ServerLevel level, LevelState state, Set<BlockPos> candidates) {
        for (ChunkPos pos : List.copyOf(state.loadedChunks)) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
            if (chunk != null) {
                candidates.addAll(chunk.getBlockEntitiesPos());
                state.loadedChunks.remove(pos);
            }
        }
    }

    private static void scanContainer(ServerLevel level, LevelState state, RandomizableContainerBlockEntity container,
                                      long now, Set<UUID> consumed, List<Runnable> bursts) {
        BlockPos pos = container.getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        long next = Long.MAX_VALUE;

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            int index = slot;
            ItemStack stack = container.getItem(index);
            FuseState fuse = fuse(stack);
            if (fuse == null) {
                continue;
            }

            if (!consume(stack, now, consumed, replacement -> setContainerItem(container, index, replacement),
                    triggered -> bursts.add(() -> FirecrackerExplosion.burst(level, center, null, triggered.owner())))) {
                next = Math.min(next, fuse.deadline());
            }
        }

        if (next != Long.MAX_VALUE) {
            state.deadlines.put(pos, next);
        }
    }

    private static void setContainerItem(RandomizableContainerBlockEntity container, int slot, ItemStack stack) {
        container.setItem(slot, stack);
        if (container instanceof HopperBlockEntity) {
            container.setChanged();
        }
    }

    private static boolean consume(ItemStack stack, long now, Set<UUID> consumed, Consumer<ItemStack> write,
                                   Consumer<FuseState> trigger) {
        FuseState fuse = fuse(stack);
        if (fuse == null || !fuse.isDue(now)) {
            return false;
        }

        boolean first = consumed.add(fuse.id());
        ItemStack remainder = stack.copyWithCount(stack.getCount() - 1);
        if (!remainder.isEmpty()) {
            remainder.remove(FirecrackerContent.FUSE.get());
        }

        write.accept(remainder);
        if (first) {
            trigger.accept(fuse);
        }

        return true;
    }

    @Nullable
    private static FuseState fuse(ItemStack stack) {
        return stack.getItem() instanceof FirecrackerItem ? stack.get(FirecrackerContent.FUSE.get()) : null;
    }

    private static boolean inChunk(BlockPos pos, ChunkPos chunk) {
        return (pos.getX() >> 4) == chunk.x && (pos.getZ() >> 4) == chunk.z;
    }

    private static void removeChunk(ServerLevel level, ChunkPos chunk) {
        LevelState state = LEVELS.get(level);
        if (state != null) {
            state.loadedChunks.remove(chunk);
            state.dirtyContainers.removeIf(pos -> inChunk(pos, chunk));
            state.deadlines.keySet().removeIf(pos -> inChunk(pos, chunk));
            state.placedDeadlines.keySet().removeIf(pos -> inChunk(pos, chunk));
        }
    }

    private static void onServerThread(ServerLevel level, Runnable action) {
        if (level.getServer().isSameThread()) {
            action.run();
        } else {
            level.getServer().execute(action);
        }
    }

    private static boolean isSupported(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof ChestBlockEntity || blockEntity instanceof BarrelBlockEntity
                || blockEntity instanceof HopperBlockEntity;
    }

    private static LevelState state(ServerLevel level) {
        return LEVELS.computeIfAbsent(level, ignored -> new LevelState());
    }

    private static class LevelState {
        private final Set<BlockPos> dirtyContainers = new HashSet<>();
        private final Set<ChunkPos> loadedChunks = new HashSet<>();
        private final Map<BlockPos, Long> deadlines = new HashMap<>();
        private final Map<BlockPos, Long> placedDeadlines = new HashMap<>();
        private final Set<UUID> drops = new HashSet<>();
        private final List<Runnable> callbacks = new ArrayList<>();
    }
}
