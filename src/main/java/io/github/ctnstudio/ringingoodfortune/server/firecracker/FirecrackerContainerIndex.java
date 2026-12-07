package io.github.ctnstudio.ringingoodfortune.server.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.util.server.firecracker.FuseStackUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

public class FirecrackerContainerIndex {
    private final Set<BlockPos> dirtyContainers = new HashSet<>();
    private final Set<ChunkPos> loadedChunks = new HashSet<>();
    private final Map<BlockPos, Long> deadlines = new HashMap<>();

    public void markDirty(BlockPos pos) {
        dirtyContainers.add(pos.immutable());
    }

    public void chunkLoaded(ChunkPos chunk) {
        loadedChunks.add(chunk);
    }

    public void chunkUnloaded(ChunkPos chunk) {
        loadedChunks.remove(chunk);
        dirtyContainers.removeIf(pos -> FirecrackerScheduler.inChunk(pos, chunk));
        deadlines.keySet().removeIf(pos -> FirecrackerScheduler.inChunk(pos, chunk));
    }

    public void consumeDue(ServerLevel level, long now, Set<UUID> consumed, List<Runnable> bursts) {
        Set<BlockPos> candidates = new HashSet<>(dirtyContainers);
        dirtyContainers.clear();
        addRestoredContainers(level, candidates);

        deadlines.forEach((pos, deadline) -> {
            if (deadline <= now) {
                candidates.add(pos);
            }
        });

        for (BlockPos pos : candidates) {
            deadlines.remove(pos);
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null || !(chunk.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container)
                    || container.isRemoved() || !isSupported(container) || container.getLootTable() != null) {
                continue;
            }

            scanContainer(level, container, now, consumed, bursts);
        }
    }

    private void addRestoredContainers(ServerLevel level, Set<BlockPos> candidates) {
        for (ChunkPos pos : List.copyOf(loadedChunks)) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
            if (chunk != null) {
                candidates.addAll(chunk.getBlockEntitiesPos());
                loadedChunks.remove(pos);
            }
        }
    }

    private void scanContainer(ServerLevel level, RandomizableContainerBlockEntity container, long now,
                               Set<UUID> consumed, List<Runnable> bursts) {
        BlockPos pos = container.getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        long next = Long.MAX_VALUE;

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            int index = slot;
            ItemStack stack = container.getItem(index);
            FuseState storedFuse = FuseStackUtil.fuse(stack);
            if (storedFuse != null && storedFuse.wasEnvironmentExposed()) {
                stack = stack.copy();
                FuseExposure.clearEnvironmentExposure(stack);
                setContainerItem(container, index, stack);
            }
            FuseState fuse = FuseStackUtil.firecrackerFuse(stack);
            if (fuse == null) {
                continue;
            }

            boolean matchCracker = FirecrackerItem.isMatchCracker(stack);
            if (!FuseStackUtil.consume(stack, fuse, now, consumed,
                    replacement -> setContainerItem(container, index, replacement),
                    triggered -> bursts.add(() -> {
                        if (matchCracker) {
                            FirecrackerExplosion.burstLight(level, center, null, triggered.owner());
                        } else {
                            FirecrackerExplosion.burst(level, center, null, triggered.owner());
                        }
                        scrambleAndEject(level, container, pos, triggered.owner());
                    }))) {
                next = Math.min(next, fuse.deadline());
            }
        }

        if (next != Long.MAX_VALUE) {
            deadlines.put(pos, next);
        }
    }

    private static void scrambleAndEject(ServerLevel level, RandomizableContainerBlockEntity container,
                                         BlockPos pos, @Nullable UUID owner) {
        if (container.isRemoved() || container.getLootTable() != null) {
            return;
        }

        int size = container.getContainerSize();
        if (size <= 0) {
            return;
        }

        RandomSource random = level.getRandom();
        List<ItemStack> contents = new ArrayList<>(size);
        for (int slot = 0; slot < size; slot++) {
            contents.add(container.getItem(slot).copy());
        }
        for (int index = size - 1; index > 0; index--) {
            int swap = random.nextInt(index + 1);
            ItemStack temp = contents.get(index);
            contents.set(index, contents.get(swap));
            contents.set(swap, temp);
        }

        List<Integer> nonEmptySlots = new ArrayList<>();
        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = contents.get(slot);
            container.setItem(slot, stack);
            if (!stack.isEmpty()) {
                nonEmptySlots.add(slot);
            }
        }

        for (int index = nonEmptySlots.size() - 1; index > 0; index--) {
            int swap = random.nextInt(index + 1);
            int temp = nonEmptySlots.get(index);
            nonEmptySlots.set(index, nonEmptySlots.get(swap));
            nonEmptySlots.set(swap, temp);
        }

        int ejectCount = Math.min(nonEmptySlots.size(), 2 + random.nextInt(3));
        for (int i = 0; i < ejectCount; i++) {
            int slot = nonEmptySlots.get(i);
            ItemStack ejected = container.getItem(slot).copy();
            container.setItem(slot, ItemStack.EMPTY);
            if (!ejected.isEmpty()) {
                ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, ejected);
                drop.setDeltaMovement(
                        (random.nextDouble() - 0.5) * 0.44,
                        0.35 + random.nextDouble() * 0.2,
                        (random.nextDouble() - 0.5) * 0.44);
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
        }

        container.setChanged();
        if (owner != null) {
            ServerPlayer ownerPlayer = level.getServer().getPlayerList().getPlayer(owner);
            if (ownerPlayer != null) {
                ModCriteriaTriggers.CHEST_PRANK.get().trigger(ownerPlayer);
            }
        }
    }

    private static void setContainerItem(RandomizableContainerBlockEntity container, int slot, ItemStack stack) {
        container.setItem(slot, stack);
        if (container instanceof HopperBlockEntity) {
            container.setChanged();
        }
    }

    public static boolean isSupported(@Nullable BlockEntity blockEntity) {
        return blockEntity instanceof ChestBlockEntity || blockEntity instanceof BarrelBlockEntity
                || blockEntity instanceof HopperBlockEntity;
    }
}
