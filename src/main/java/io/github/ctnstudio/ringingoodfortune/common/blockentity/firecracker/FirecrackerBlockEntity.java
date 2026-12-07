package io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseMode;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FirecrackerBlockEntity extends BlockEntity {
    private static final String FUSE_TAG = "Fuse";
    private static final String FUEL_TAG = "RemainingFuel";
    @Nullable
    private FuseState fuse;
    private int remainingFuel;
    private boolean queued;

    public FirecrackerBlockEntity(BlockPos position, BlockState state) {
        super(ModBlockEntityTypes.FIRECRACKER.get(), position, state);
    }

    public boolean ignite(ServerLevel server, @Nullable UUID owner) {
        if (fuse != null) {
            return false;
        }

        startFuse(server, FuseState.ignite(server, owner));
        return true;
    }

    public void startFuse(ServerLevel server, FuseState state) {
        fuse = state;
        remainingFuel = state.remaining(FuseState.now(server));
        if (!getBlockState().getValue(FirecrackerBlock.LIT)) {
            server.setBlock(worldPosition, getBlockState().setValue(FirecrackerBlock.LIT, true), Block.UPDATE_ALL);
        }

        setChanged();
        watchOrWake(server);
    }

    private FuseMode mode() {
        return ((FirecrackerBlock) getBlockState().getBlock()).fuseMode();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) {
            watchOrWake(server);
        }
    }

    private void watchOrWake(ServerLevel server) {
        if (fuse != null && mode() == FuseMode.DEADLINE) {
            FirecrackerScheduler.watchPlaced(server, worldPosition, fuse.deadline());
        } else {
            wake(server);
        }
    }

    public void wake(ServerLevel server) {
        if (fuse == null) {
            return;
        }

        int remaining = remaining(server);
        if (remaining <= 0) {
            queue(server);
        } else if (mode() == FuseMode.DEADLINE) {
            FirecrackerScheduler.watchPlaced(server, worldPosition, fuse.deadline());
        }
    }

    public void advance(ServerLevel server) {
        if (fuse == null) {
            return;
        }

        if (mode() == FuseMode.BLOCK_ENTITY_TICKS && remainingFuel > 0) {
            remainingFuel--;
            setChanged();
        }

        wake(server);
    }

    public void accelerateDeadline(ServerLevel server, int reduction) {
        if (fuse == null || mode() != FuseMode.RANDOM_TICK_ACCELERATION || reduction <= 0) {
            return;
        }

        long now = FuseState.now(server);
        if (!fuse.isDue(now)) {
            fuse = fuse.withRemaining(now, Math.max(0, fuse.remaining(now) - reduction));
            setChanged();
        }

        wake(server);
    }

    private int remaining(ServerLevel server) {
        if (fuse == null) {
            return 0;
        }

        return mode() == FuseMode.BLOCK_ENTITY_TICKS
                ? remainingFuel : fuse.remaining(FuseState.now(server));
    }

    @Nullable
    public FuseState itemFuse(ServerLevel server) {
        if (fuse != null && mode() == FuseMode.BLOCK_ENTITY_TICKS) {
            return fuse.withRemaining(FuseState.now(server), remainingFuel);
        }

        return fuse;
    }

    private void queue(ServerLevel server) {
        if (queued || fuse == null) {
            return;
        }

        queued = true;
        UUID id = fuse.id();
        FirecrackerScheduler.queue(server, () -> settle(server, id));
    }

    private void settle(ServerLevel server, UUID id) {
        queued = false;
        if (isRemoved() || !server.hasChunkAt(worldPosition) || server.getBlockEntity(worldPosition) != this
                || fuse == null || !id.equals(fuse.id()) || remaining(server) > 0) {
            return;
        }

        UUID owner = fuse.owner();
        if (server.removeBlock(worldPosition, false)) {
            FirecrackerExplosion.burst(server, Vec3.atCenterOf(worldPosition), null, owner);
        } else {
            FirecrackerScheduler.watchPlaced(server, worldPosition, FuseState.now(server) + 1);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        FuseState state = level instanceof ServerLevel server ? itemFuse(server) : fuse;
        if (state != null) {
            components.set(ModDataComponents.FUSE.get(), state);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        fuse = components.get(ModDataComponents.FUSE.get());
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(FUSE_TAG);
        tag.remove(FUEL_TAG);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (fuse != null) {
            FuseState.CODEC.encodeStart(NbtOps.INSTANCE, fuse).result()
                    .ifPresent(encoded -> tag.put(FUSE_TAG, encoded));
            if (mode() == FuseMode.BLOCK_ENTITY_TICKS) {
                tag.putInt(FUEL_TAG, remainingFuel);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuse = tag.contains(FUSE_TAG) ? FuseState.CODEC.parse(NbtOps.INSTANCE, tag.get(FUSE_TAG)).result().orElse(null) : null;
        remainingFuel = Math.max(0, tag.getInt(FUEL_TAG));
    }
}
