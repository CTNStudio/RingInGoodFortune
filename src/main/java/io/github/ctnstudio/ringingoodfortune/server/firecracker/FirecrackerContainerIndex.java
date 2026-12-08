package io.github.ctnstudio.ringingoodfortune.server.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsItemEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.FirecrackerItem;
import io.github.ctnstudio.ringingoodfortune.common.item.firecracker.SnapCrackerItem;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload.Style;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import io.github.ctnstudio.ringingoodfortune.util.server.firecracker.FuseStackUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FirecrackerContainerIndex {
    private static final int MAX_PHYSICAL_ENTITIES_PER_SLOT = 6;
    private static final float CHAIN_DETONATE_CHANCE = 0.30F;
    private static final float CHAIN_IGNITE_THRESHOLD = 0.80F;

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

            int stackCount = stack.getCount();
            boolean matchCracker = FirecrackerItem.isMatchCracker(stack);
            boolean waterCracker = FirecrackerWaterproof.isFloating(stack);
            if (!FuseStackUtil.consume(stack, fuse, now, consumed,
                    replacement -> setContainerItem(container, index, stackCount > 1 ? ItemStack.EMPTY : replacement),
                    triggered -> bursts.add(() -> {
                        detonateStackBurst(level, center, stackCount, matchCracker, waterCracker, triggered.owner());
                        scrambleAndEject(level, container, pos, triggered.owner());
                    }))) {
                next = Math.min(next, fuse.deadline());
            }
        }

        if (next != Long.MAX_VALUE) {
            deadlines.put(pos, next);
        }
    }

    public static boolean triggerByExplosion(ServerLevel level, RandomizableContainerBlockEntity container,
                                             @Nullable UUID owner) {
        if (container.isRemoved() || !isSupported(container) || container.getLootTable() != null) {
            return false;
        }
        BlockPos pos = container.getBlockPos();
        Vec3 center = Vec3.atCenterOf(pos);
        RandomSource random = level.getRandom();
        boolean detonatedAny = false;
        boolean ignitedAny = false;

        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.isEmpty() || !isExplosiveStack(stack)) {
                continue;
            }
            float roll = random.nextFloat();
            if (roll >= CHAIN_IGNITE_THRESHOLD) {
                continue;
            }
            int count = stack.getCount();
            if (roll < CHAIN_DETONATE_CHANCE || !(stack.getItem() instanceof FirecrackerItem)) {
                setContainerItem(container, slot, ItemStack.EMPTY);
                detonateContainerExplosiveStack(level, center, stack, count, owner);
                detonatedAny = true;
            } else if (!stack.has(ModDataComponents.FUSE.get())) {
                ItemStack lit = stack.copy();
                int duration = FirecrackerItem.isMatchCracker(lit)
                        ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
                int remaining = 1 + random.nextInt(duration);
                lit.set(ModDataComponents.FUSE.get(),
                        FuseState.ignite(level, owner, duration).withRemaining(FuseState.now(level), remaining));
                setContainerItem(container, slot, lit);
                ignitedAny = true;
            }
        }

        if (ignitedAny) {
            container.setChanged();
            FirecrackerScheduler.containerChanged(level, pos, container);
        }
        if (detonatedAny) {
            scrambleAndEject(level, container, pos, owner);
        }
        return detonatedAny || ignitedAny;
    }

    public static boolean isExplosiveStack(ItemStack stack) {
        return stack.getItem() instanceof FirecrackerItem
                || stack.getItem() instanceof SnapCrackerItem
                || stack.is(ModItems.FESTIVAL_FIREWORK.get())
                || stack.is(ModItems.BIG_FIREWORK.get())
                || stack.is(ModItems.TWO_STAGE_FIRECRACKER.get())
                || stack.is(ModItems.FIRECRACKER_STRING.get())
                || stack.is(ModItems.EXPLOSIVE_BAMBOO.get());
    }

    public static void detonateStackBurst(ServerLevel level, Vec3 center, int count, boolean matchCracker,
                                          boolean waterCracker, @Nullable UUID owner) {
        int pops = Math.min(4, 1 + Math.max(0, count - 1) / 4);
        RandomSource random = level.getRandom();
        for (int index = 0; index < pops; index++) {
            Vec3 pos = index == 0 ? center : center.add(
                    (random.nextDouble() - 0.5) * 0.45,
                    random.nextDouble() * 0.35,
                    (random.nextDouble() - 0.5) * 0.45);
            if (matchCracker) {
                FirecrackerExplosion.burstLight(level, pos, null, owner, Style.MATCH);
            } else if (waterCracker) {
                FirecrackerExplosion.burst(level, pos, null, owner, Style.WATER);
            } else {
                FirecrackerExplosion.burst(level, pos, null, owner, Style.STANDARD);
            }
        }
    }

    private static void detonateContainerExplosiveStack(ServerLevel level, Vec3 center, ItemStack stack,
                                                        int count, @Nullable UUID owner) {
        if (stack.getItem() instanceof FirecrackerItem) {
            detonateStackBurst(level, center, count, FirecrackerItem.isMatchCracker(stack),
                    FirecrackerWaterproof.isFloating(stack), owner);
        } else if (stack.getItem() instanceof SnapCrackerItem) {
            int pops = Math.min(4, 1 + Math.max(0, count - 1) / 4);
            for (int i = 0; i < pops; i++) {
                FirecrackerExplosion.burstLight(level, center, null, owner, Style.SNAP);
            }
        } else if (stack.is(ModItems.FIRECRACKER_STRING.get())) {
            SimpleFireworkBlock.trigger(Kind.FIRECRACKER_STRING, level, center, owner);
        } else if (stack.is(ModItems.EXPLOSIVE_BAMBOO.get())) {
            SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, level, center, owner);
        } else if (stack.is(ModItems.BIG_FIREWORK.get())) {
            FirecrackerExplosion.burst(level, center, null, owner, FirecrackerExplosion.DAMAGE_PEAK);
        } else {
            FirecrackerExplosion.burst(level, center, null, owner, FirecrackerExplosion.DAMAGE_HEAVY);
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
                ejectItemPhysically(level, pos, ejected, owner, random);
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

    private static void ejectItemPhysically(ServerLevel level, BlockPos pos, ItemStack stack,
                                            @Nullable UUID owner, RandomSource random) {
        Vec3 spawnBase = new Vec3(pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5);
        ejectItemPhysically(level, spawnBase, stack, owner, random, 0.50, 0.34);
    }

    public static void scrambleAndEjectPlayer(ServerLevel level, ServerPlayer player, int stackCount) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        Inventory inventory = player.getInventory();
        int mainSize = inventory.items.size();
        if (mainSize <= 0) {
            return;
        }

        RandomSource random = level.getRandom();
        List<ItemStack> contents = new ArrayList<>(mainSize);
        for (int slot = 0; slot < mainSize; slot++) {
            contents.add(inventory.getItem(slot).copy());
        }
        for (int index = mainSize - 1; index > 0; index--) {
            int swap = random.nextInt(index + 1);
            ItemStack temp = contents.get(index);
            contents.set(index, contents.get(swap));
            contents.set(swap, temp);
        }

        List<Integer> nonEmptySlots = new ArrayList<>();
        for (int slot = 0; slot < mainSize; slot++) {
            ItemStack stack = contents.get(slot);
            inventory.setItem(slot, stack);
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

        int bonus = Math.max(0, stackCount - 1) / 6;
        int ejectCount = Math.min(nonEmptySlots.size(), Math.min(8, 2 + random.nextInt(3) + bonus));
        Vec3 spawnBase = player.position().add(0.0, 1.0, 0.0);
        for (int index = 0; index < ejectCount; index++) {
            int slot = nonEmptySlots.get(index);
            ItemStack ejected = inventory.getItem(slot).copy();
            inventory.setItem(slot, ItemStack.EMPTY);
            if (!ejected.isEmpty()) {
                ejectItemPhysically(level, spawnBase, ejected, player.getUUID(), random, 0.62, 0.38);
            }
        }

        inventory.setChanged();
        player.containerMenu.broadcastChanges();
    }

    private static void ejectItemPhysically(ServerLevel level, Vec3 spawnBase, ItemStack stack,
                                            @Nullable UUID owner, RandomSource random,
                                            double horizSpread, double minUpward) {
        if (!isPhysicalPropItem(stack)) {
            Vec3 origin = spawnBase.add(
                    (random.nextDouble() - 0.5) * 0.35,
                    random.nextDouble() * 0.25,
                    (random.nextDouble() - 0.5) * 0.35);
            Vec3 velocity = new Vec3(
                    (random.nextDouble() - 0.5) * horizSpread,
                    minUpward + random.nextDouble() * 0.24,
                    (random.nextDouble() - 0.5) * horizSpread);
            if (!spawnPhysicsItem(level, origin, velocity, stack, random)) {
                spawnItemDrop(level, origin, stack, random);
            }
            return;
        }

        int physicalCount = Math.min(stack.getCount(), MAX_PHYSICAL_ENTITIES_PER_SLOT);
        for (int index = 0; index < physicalCount; index++) {
            ItemStack single = stack.copyWithCount(1);
            Vec3 origin = spawnBase.add(
                    (random.nextDouble() - 0.5) * 0.35,
                    random.nextDouble() * 0.25,
                    (random.nextDouble() - 0.5) * 0.35);
            Vec3 velocity = new Vec3(
                    (random.nextDouble() - 0.5) * horizSpread,
                    minUpward + random.nextDouble() * 0.24,
                    (random.nextDouble() - 0.5) * horizSpread);
            if (!spawnPhysicalProp(level, origin, velocity, single, owner, random)) {
                spawnItemDrop(level, origin, single, random);
            }
        }

        int remainder = stack.getCount() - physicalCount;
        if (remainder > 0) {
            Vec3 velocity = new Vec3(
                    (random.nextDouble() - 0.5) * horizSpread,
                    minUpward + random.nextDouble() * 0.22,
                    (random.nextDouble() - 0.5) * horizSpread);
            if (!spawnPhysicsItem(level, spawnBase, velocity, stack.copyWithCount(remainder), random)) {
                spawnItemDrop(level, spawnBase, stack.copyWithCount(remainder), random);
            }
        }
    }

    private static boolean spawnPhysicsItem(ServerLevel level, Vec3 origin, Vec3 velocity,
                                            ItemStack stack, RandomSource random) {
        PhysicsItemEntity entity = PhysicsItemEntity.create(level, stack, 20);
        entity.setPos(origin.x, origin.y, origin.z);
        entity.setOldPosAndRot();
        entity.setDeltaMovement(velocity);
        entity.setAirborne(true);
        entity.setAngularVelocity(
                (random.nextFloat() - 0.5F) * 28.0F,
                (random.nextFloat() - 0.5F) * 24.0F,
                (random.nextFloat() - 0.5F) * 28.0F);
        return level.addFreshEntity(entity);
    }

    private static boolean isPhysicalPropItem(ItemStack stack) {
        return isExplosiveStack(stack)
                || stack.is(ModItems.IRON_BASIN.get())
                || stack.is(Items.BUCKET);
    }

    private static boolean spawnPhysicalProp(ServerLevel level, Vec3 origin, Vec3 velocity, ItemStack single,
                                             @Nullable UUID owner, RandomSource random) {
        if (single.getItem() instanceof SnapCrackerItem) {
            ThrownSnapCracker snap = new ThrownSnapCracker(ModEntityTypes.THROWN_SNAP_CRACKER.get(), level);
            snap.setPos(origin.x, origin.y, origin.z);
            snap.setItem(single);
            snap.setDeltaMovement(velocity);
            return level.addFreshEntity(snap);
        }

        PhysicsPropEntity prop;
        if (single.getItem() instanceof FirecrackerItem) {
            ThrownFirecracker cracker = new ThrownFirecracker(ModEntityTypes.THROWN_FIRECRACKER.get(), level);
            if (!single.has(ModDataComponents.FUSE.get()) && random.nextFloat() < 0.45F) {
                int duration = FirecrackerItem.isMatchCracker(single)
                        ? FuseState.MATCH_CRACKER_DURATION : FuseState.STANDARD_DURATION;
                int remaining = Math.max(8, 1 + random.nextInt(duration));
                single.set(ModDataComponents.FUSE.get(),
                        FuseState.ignite(level, owner, duration).withRemaining(FuseState.now(level), remaining));
            }
            cracker.setItem(single);
            prop = cracker;
        } else if (single.is(ModItems.IRON_BASIN.get()) || single.is(Items.BUCKET)) {
            FlyingBasinEntity basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), level);
            basin.setBucket(single.is(Items.BUCKET));
            prop = basin;
        } else if (single.is(ModItems.FIRECRACKER_STRING.get()) || single.is(ModItems.EXPLOSIVE_BAMBOO.get())) {
            prop = SimpleFireworkEntity.create(level, single);
        } else {
            FireworkCarrierEntity carrier;
            if (single.is(ModItems.FESTIVAL_FIREWORK.get())) {
                FestivalFireworkEntity festival = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), level);
                festival.setIgnited(false);
                festival.setFuseTicks(0);
                carrier = festival;
            } else if (single.is(ModItems.TWO_STAGE_FIRECRACKER.get())) {
                TwoStageFirecrackerEntity twoStage = new TwoStageFirecrackerEntity(ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), level);
                twoStage.setIgnited(false);
                twoStage.setFuseTicks(0);
                carrier = twoStage;
            } else {
                carrier = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), level);
            }
            carrier.setWaterproof(FirecrackerWaterproof.hasCoating(single));
            carrier.setFireworks(single.get(DataComponents.FIREWORKS));
            prop = carrier;
        }

        prop.setPos(origin.x, origin.y, origin.z);
        prop.setOldPosAndRot();
        prop.setDeltaMovement(velocity);
        prop.setAirborne(true);
        prop.setAngularVelocity(
                (random.nextFloat() - 0.5F) * 26.0F,
                (random.nextFloat() - 0.5F) * 24.0F,
                (random.nextFloat() - 0.5F) * 26.0F);
        boolean added = level.addFreshEntity(prop);
        if (added && prop instanceof ThrownFirecracker cracker) {
            cracker.checkFuse(level);
        }
        return added;
    }

    private static void spawnItemDrop(ServerLevel level, Vec3 origin, ItemStack stack, RandomSource random) {
        ItemEntity drop = new ItemEntity(level, origin.x, origin.y, origin.z, stack);
        drop.setDeltaMovement(
                (random.nextDouble() - 0.5) * 0.44,
                0.35 + random.nextDouble() * 0.2,
                (random.nextDouble() - 0.5) * 0.44);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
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
