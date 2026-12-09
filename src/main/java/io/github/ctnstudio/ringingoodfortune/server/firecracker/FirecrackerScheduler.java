package io.github.ctnstudio.ringingoodfortune.server.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker.FirecrackerBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SparklerItem;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.server.firecracker.FuseStackUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;

public class FirecrackerScheduler {
    private static final int CHAIN_MIN_DELAY_TICKS = 2;
    private static final int CHAIN_MAX_DELAY_TICKS = 4;
    private static final Map<ServerLevel, LevelState> LEVELS = new HashMap<>();

    public static void queue(ServerLevel level, Runnable recheckAndConsume) {
        onServerThread(level, () -> {
            state(level).callbacks.add(recheckAndConsume);
        });
    }

    public static int randomChainDelay(RandomSource random) {
        return CHAIN_MIN_DELAY_TICKS + random.nextInt(CHAIN_MAX_DELAY_TICKS - CHAIN_MIN_DELAY_TICKS + 1);
    }

    public static boolean scheduleChainBlock(ServerLevel level, BlockPos pos, int delayTicks, Runnable action) {
        BlockPos position = pos.immutable();
        return onServerThread(level, () -> {
            LevelState state = state(level);
            if (!state.pendingChainBlocks.add(position)) {
                return false;
            }
            state.delayedChainTasks.add(new DelayedChainTask(FuseState.now(level) + delayTicks,
                    position, null, new ChunkPos(position), action));
            return true;
        });
    }

    public static boolean scheduleChainEntity(ServerLevel level, UUID entityId, int delayTicks, Runnable action) {
        return onServerThread(level, () -> {
            LevelState state = state(level);
            if (!state.pendingChainEntities.add(entityId)) {
                return false;
            }
            state.delayedChainTasks.add(new DelayedChainTask(FuseState.now(level) + delayTicks,
                    null, entityId, null, action));
            return true;
        });
    }

    public static void scheduleChainAction(ServerLevel level, BlockPos anchorPos, int delayTicks, Runnable action) {
        ChunkPos chunk = new ChunkPos(anchorPos);
        onServerThread(level, () -> {
            state(level).delayedChainTasks.add(new DelayedChainTask(FuseState.now(level) + delayTicks,
                    null, null, chunk, action));
        });
    }

    public static void watchPlaced(ServerLevel level, BlockPos pos, long deadline) {
        BlockPos position = pos.immutable();
        onServerThread(level, () -> {
            state(level).placedDeadlines.put(position, deadline);
        });
    }

    public static void containerChanged(ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity) {
        if (FirecrackerContainerIndex.isSupported(blockEntity)) {
            state(level).containers.markDirty(pos);
        }
    }

    public static void chunkLoaded(ServerLevel level, ChunkPos chunk) {
        onServerThread(level, () -> state(level).containers.chunkLoaded(chunk));
    }

    public static void chunkUnloaded(ServerLevel level, ChunkPos chunk) {
        onServerThread(level, () -> removeChunk(level, chunk));
    }

    public static void itemJoined(ServerLevel level, ItemEntity item) {
        if (FuseStackUtil.fuse(item.getItem()) != null) {
            UUID id = item.getUUID();
            onServerThread(level, () -> {
                state(level).drops.add(id);
            });
        }
    }

    public static void itemTicked(ServerLevel level, ItemEntity item) {
        if (!item.isRemoved() && FuseStackUtil.fuse(item.getItem()) != null) {
            state(level).drops.add(item.getUUID());
        }
    }

    public static void levelUnloaded(ServerLevel level) {
        LEVELS.remove(level);
    }

    public static void serverStopped(MinecraftServer server) {
        LEVELS.keySet().removeIf(level -> level.getServer() == server);
    }

    public static void serverTick(MinecraftServer server) {
        Set<UUID> consumed = new HashSet<>();
        List<Runnable> bursts = new ArrayList<>();
        List<Runnable> callbacks = new ArrayList<>();
        List<Runnable> delayedChainActions = new ArrayList<>();

        for (ServerLevel level : server.getAllLevels()) {
            LevelState state = state(level);
            long now = FuseState.now(level);
            wakePlaced(level, state, now);
            callbacks.addAll(state.callbacks);
            state.callbacks.clear();
            state.delayedChainTasks.removeIf(task -> {
                if (task.executeAt > now) {
                    return false;
                }
                state.pendingChainBlocks.remove(task.blockPos);
                state.pendingChainEntities.remove(task.entityId);
                delayedChainActions.add(task.action);
                return true;
            });

            for (ServerPlayer player : level.players()) {
                consumePlayer(level, player, now, consumed, bursts);
            }

            consumeDrops(level, state, now, consumed, bursts);
            state.containers.consumeDue(level, now, consumed, bursts);
        }

        bursts.forEach(Runnable::run);
        callbacks.forEach(Runnable::run);
        delayedChainActions.forEach(Runnable::run);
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
            InteractionHand hand = slot == inventory.selected ? InteractionHand.MAIN_HAND
                    : slot == Inventory.SLOT_OFFHAND ? InteractionHand.OFF_HAND : null;
            if (hand != null && !player.isSpectator()) {
                Vec3 handPosition = FuseExposure.handPoint(player, hand);
                changed |= FuseExposure.tickStack(level, held, handPosition, new AABB(handPosition, handPosition));
            } else {
                changed |= FuseExposure.tickStack(level, held, pos, null);
            }
            boolean sparkler = SparklerItem.isLit(held);
            boolean matchCracker = FirecrackerItem.isMatchCracker(held);
            boolean waterCracker = FirecrackerWaterproof.isFloating(held);
            int stackCount = held.getCount();
            int index = slot;
            changed |= FuseStackUtil.consume(held, FuseStackUtil.fuse(held), now, consumed,
                    stack -> inventory.setItem(index, stack),
                    fuse -> bursts.add(sparkler
                            ? () -> extinguishSparkler(level, pos)
                            : () -> {
                                FirecrackerContainerIndex.detonateStackBurst(level, pos, stackCount,
                                        matchCracker, waterCracker, fuse.owner());
                                FirecrackerContainerIndex.scrambleAndEjectPlayer(level, player, stackCount);
                            }));
        }

        ItemStack carried = menu.getCarried();
        changed |= FuseExposure.tickStack(level, carried, pos, null);
        boolean carriedSparkler = SparklerItem.isLit(carried);
        boolean carriedMatchCracker = FirecrackerItem.isMatchCracker(carried);
        boolean carriedWaterCracker = FirecrackerWaterproof.isFloating(carried);
        int carriedCount = carried.getCount();
        changed |= FuseStackUtil.consume(carried, FuseStackUtil.fuse(carried), now, consumed, menu::setCarried,
                fuse -> bursts.add(carriedSparkler
                        ? () -> extinguishSparkler(level, pos)
                        : () -> {
                            FirecrackerContainerIndex.detonateStackBurst(level, pos, carriedCount,
                                    carriedMatchCracker, carriedWaterCracker, fuse.owner());
                            FirecrackerContainerIndex.scrambleAndEjectPlayer(level, player, carriedCount);
                        }));

        if (changed) {
            inventory.setChanged();
            menu.broadcastChanges();
        }
    }

    private static void consumeDrops(ServerLevel level, LevelState state, long now, Set<UUID> consumed,
                                     List<Runnable> bursts) {
        for (UUID id : List.copyOf(state.drops)) {
            if (!(level.getEntity(id) instanceof ItemEntity item) || item.isRemoved()) {
                state.drops.remove(id);
                continue;
            }
            ItemStack stack = item.getItem();
            FuseState fuse = FuseStackUtil.fuse(stack);
            if (fuse == null) {
                state.drops.remove(id);
                continue;
            }

            Vec3 pos = item.position();
            ItemStack exposed = stack.copy();
            if (FuseExposure.tickStack(level, exposed, pos, item.getBoundingBox())) {
                item.setItem(exposed);
                stack = exposed;
                fuse = FuseStackUtil.fuse(stack);
                if (fuse == null) {
                    state.drops.remove(id);
                    continue;
                }
            }
            boolean sparkler = SparklerItem.isLit(stack);
            boolean matchCracker = FirecrackerItem.isMatchCracker(stack);
            boolean waterCracker = FirecrackerWaterproof.isFloating(stack);
            int stackCount = stack.getCount();
            if (FuseStackUtil.consume(stack, fuse, now, consumed, replacement -> replaceDrop(item, replacement),
                    triggered -> bursts.add(sparkler
                            ? () -> extinguishSparkler(level, pos)
                            : () -> FirecrackerContainerIndex.detonateStackBurst(level, pos, stackCount,
                                    matchCracker, waterCracker, triggered.owner())))) {
                state.drops.remove(id);
            }
        }
    }

    private static void extinguishSparkler(ServerLevel level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.35F, 1.8F);
    }

    private static void replaceDrop(ItemEntity item, ItemStack stack) {
        if (stack.isEmpty()) {
            item.discard();
        } else {
            item.setItem(stack);
        }
    }

    static boolean inChunk(BlockPos pos, ChunkPos chunk) {
        return (pos.getX() >> 4) == chunk.x && (pos.getZ() >> 4) == chunk.z;
    }

    private static void removeChunk(ServerLevel level, ChunkPos chunk) {
        LevelState state = LEVELS.get(level);
        if (state != null) {
            state.containers.chunkUnloaded(chunk);
            state.placedDeadlines.keySet().removeIf(pos -> inChunk(pos, chunk));
            state.delayedChainTasks.removeIf(task -> {
                if (!chunk.equals(task.chunkPos)) {
                    return false;
                }
                state.pendingChainBlocks.remove(task.blockPos);
                return true;
            });
            state.pendingChainBlocks.removeIf(pos -> inChunk(pos, chunk));
        }
    }

    private static void onServerThread(ServerLevel level, Runnable action) {
        if (level.getServer().isSameThread()) {
            action.run();
        } else {
            level.getServer().execute(action);
        }
    }

    private static boolean onServerThread(ServerLevel level, Supplier<Boolean> action) {
        MinecraftServer server = level.getServer();
        return server.isSameThread() ? action.get() : server.submit(action).join();
    }

    private static LevelState state(ServerLevel level) {
        return LEVELS.computeIfAbsent(level, ignored -> new LevelState());
    }

    private static class LevelState {
        private final FirecrackerContainerIndex containers = new FirecrackerContainerIndex();
        private final Map<BlockPos, Long> placedDeadlines = new HashMap<>();
        private final Set<UUID> drops = new HashSet<>();
        private final List<Runnable> callbacks = new ArrayList<>();
        private final List<DelayedChainTask> delayedChainTasks = new ArrayList<>();
        private final Set<BlockPos> pendingChainBlocks = new HashSet<>();
        private final Set<UUID> pendingChainEntities = new HashSet<>();
    }

    private static final class DelayedChainTask {
        private final long executeAt;
        private final @Nullable BlockPos blockPos;
        private final @Nullable UUID entityId;
        private final @Nullable ChunkPos chunkPos;
        private final Runnable action;

        private DelayedChainTask(long executeAt, @Nullable BlockPos blockPos, @Nullable UUID entityId,
                                 @Nullable ChunkPos chunkPos, Runnable action) {
            this.executeAt = executeAt;
            this.blockPos = blockPos;
            this.entityId = entityId;
            this.chunkPos = chunkPos;
            this.action = action;
        }
    }
}
