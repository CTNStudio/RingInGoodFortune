package io.github.ctnstudio.ringingoodfortune.common.blockentity.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.FuseWireBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.BigFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.FestivalFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.SimpleFireworkBlock.Kind;
import io.github.ctnstudio.ringingoodfortune.common.block.firework.TwoStageFirecrackerBlock;
import io.github.ctnstudio.ringingoodfortune.common.blockentity.geo.GeoPropBlockEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FestivalFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.RideableFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.TwoStageFirecrackerEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlockEntityTypes;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FirecrackerWaterproof;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class FuseWireBlockEntity extends BlockEntity {
    private static final String BURNING_TAG = "Burning";
    private static final String ENTRY_DIR_TAG = "EntryDir";
    private static final String START_TIME_TAG = "StartGameTime";
    private static final String ACTIVATED_CENTER_TAG = "ActivatedCenter";
    private static final String OWNER_TAG = "Owner";

    private boolean burning;
    private int entryDir = -1;
    private long startGameTime;
    private boolean activatedCenter;
    @Nullable
    private UUID ownerUuid;

    public FuseWireBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.FUSE_WIRE.get(), pos, state);
    }

    public boolean isBurning() {
        return burning;
    }

    @Nullable
    public Direction getEntryDirection() {
        return entryDir >= 0 && entryDir < 4 ? Direction.from2DDataValue(entryDir) : null;
    }

    public int getBurnTicks() {
        return getBlockState().getBlock() instanceof FuseWireBlock wire
                ? wire.tier().burnTicks() : FuseWireBlock.Tier.STANDARD.burnTicks();
    }

    public float burnProgress(long gameTime, float partialTick) {
        if (!burning) {
            return 0.0F;
        }
        int total = Math.max(1, getBurnTicks());
        return Mth.clamp(((gameTime - startGameTime) + partialTick) / total, 0.0F, 1.0F);
    }

    public boolean startBurning(ServerLevel server, @Nullable Direction entry, @Nullable UUID owner) {
        if (burning) {
            return false;
        }
        this.burning = true;
        this.entryDir = entry != null && entry.getAxis().isHorizontal() ? entry.get2DDataValue() : -1;
        this.startGameTime = server.getGameTime();
        this.activatedCenter = false;
        this.ownerUuid = owner;
        BlockState litState = getBlockState().setValue(FuseWireBlock.LIT, true);
        server.setBlock(worldPosition, litState, Block.UPDATE_ALL);
        setChanged();
        server.sendBlockUpdated(worldPosition, getBlockState(), litState, Block.UPDATE_ALL);
        return true;
    }

    public void tickServer(ServerLevel server) {
        if (!burning || isRemoved()) {
            return;
        }
        int totalTicks = Math.max(1, getBurnTicks());
        long elapsed = server.getGameTime() - startGameTime;

        if (!activatedCenter && elapsed >= totalTicks / 2) {
            activatedCenter = true;
            activateNearbyTargets(server);
        }

        if (elapsed >= totalTicks) {
            propagateAndFinish(server);
        }
    }

    private void propagateAndFinish(ServerLevel server) {
        BlockState state = getBlockState();
        activateNearbyTargets(server);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos nextPos = worldPosition.relative(dir);
            if (!server.hasChunkAt(nextPos)) {
                continue;
            }
            BlockState nextState = server.getBlockState(nextPos);
            if (nextState.getBlock() instanceof FuseWireBlock && !nextState.getValue(FuseWireBlock.LIT)) {
                FuseWireBlock.ignite(server, nextPos, dir.getOpposite(), ownerUuid);
            }
        }
        if (server.removeBlock(worldPosition, false)) {
            server.sendParticles(ParticleTypes.SMOKE,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.08, worldPosition.getZ() + 0.5,
                    4, 0.14, 0.04, 0.14, 0.01);
        }
        if (state.getValue(FuseWireBlock.LIT)) {
            burning = false;
        }
    }

    private void activateNearbyTargets(ServerLevel server) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            activateTargetBlock(server, worldPosition.relative(dir));
        }
        activateTargetBlock(server, worldPosition.above());

        Vec3 center = Vec3.atBottomCenterOf(worldPosition).add(0.0, 0.25, 0.0);
        List<Entity> entities = server.getEntities((Entity) null, new AABB(center, center).inflate(0.95),
                Entity::isAlive);
        for (Entity entity : entities) {
            activateTargetEntity(server, entity);
        }
    }

    private void activateTargetBlock(ServerLevel server, BlockPos pos) {
        if (!server.hasChunkAt(pos)) {
            return;
        }
        BlockState state = server.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof FirecrackerBlock) {
            if (!state.getValue(FirecrackerBlock.LIT)
                    && server.getBlockEntity(pos) instanceof FirecrackerBlockEntity blockEntity) {
                blockEntity.ignite(server, ownerUuid);
                server.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.8F, 1.25F);
            }
            return;
        }
        if (block instanceof SimpleFireworkBlock simple) {
            if (server.removeBlock(pos, false)) {
                if (simple.kind() == Kind.FIRECRACKER_STRING) {
                    SimpleFireworkBlock.spawnBurningString(server, Vec3.atBottomCenterOf(pos), ownerUuid);
                } else {
                    SimpleFireworkBlock.trigger(Kind.EXPLOSIVE_BAMBOO, server, Vec3.atCenterOf(pos), ownerUuid);
                }
            }
            return;
        }
        if (block instanceof TntBlock) {
            block.onCaughtFire(state, server, pos, null, null);
            server.removeBlock(pos, false);
            return;
        }
        GeoPropBlockEntity propBlock = server.getBlockEntity(pos) instanceof GeoPropBlockEntity geo ? geo : null;
        if (block instanceof FestivalFireworkBlock) {
            FestivalFireworkEntity firework = new FestivalFireworkEntity(ModEntityTypes.FESTIVAL_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firework.setFireworks(propBlock.getFireworks());
            }
            firework.ignite(ownerUuid);
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.9F, 1.2F);
            }
        } else if (block instanceof BigFireworkBlock) {
            RideableFireworkEntity firework = new RideableFireworkEntity(ModEntityTypes.RIDEABLE_FIREWORK.get(), server);
            firework.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firework.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firework.setFireworks(propBlock.getFireworks());
            }
            firework.ignite(ownerUuid);
            if (firework.replaceBlockAndClaimBasin(server, pos, state)) {
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        } else if (block instanceof TwoStageFirecrackerBlock) {
            TwoStageFirecrackerEntity firecracker = new TwoStageFirecrackerEntity(
                    ModEntityTypes.TWO_STAGE_FIRECRACKER.get(), server);
            firecracker.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            firecracker.setWaterproof(state.getValue(FirecrackerWaterproof.COATED));
            if (propBlock != null) {
                firecracker.setFireworks(propBlock.getFireworks());
            }
            firecracker.ignite(ownerUuid);
            if (firecracker.replaceBlockAndClaimBasin(server, pos, state)) {
                server.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 0.9F, 1.2F);
            }
        }
    }

    private void activateTargetEntity(ServerLevel server, Entity entity) {
        if (entity instanceof ThrownFirecracker thrown && !thrown.isLit()) {
            ItemStack lit = thrown.getItem().copyWithCount(1);
            lit.set(ModDataComponents.FUSE.get(), FuseState.ignite(server, ownerUuid, thrown.fuseDuration()));
            thrown.setItem(lit);
            thrown.checkFuse(server);
            server.playSound(null, thrown.getX(), thrown.getY(), thrown.getZ(), SoundEvents.FLINTANDSTEEL_USE,
                    SoundSource.BLOCKS, 0.8F, thrown.isMatchCracker() ? 1.35F : 1.2F);
        } else if (entity instanceof SimpleFireworkEntity simple && !simple.isBurning()) {
            simple.ignite(server, ownerUuid);
        } else if (entity instanceof FestivalFireworkEntity festival && !festival.isIgnited()) {
            festival.ignite(ownerUuid);
            server.playSound(null, festival.getX(), festival.getY(), festival.getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 0.9F, 1.2F);
        } else if (entity instanceof RideableFireworkEntity rideable && !rideable.isIgnited()) {
            rideable.ignite(ownerUuid);
            server.playSound(null, rideable.getX(), rideable.getY(), rideable.getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        } else if (entity instanceof TwoStageFirecrackerEntity twoStage && !twoStage.isIgnited()) {
            twoStage.ignite(ownerUuid);
            server.playSound(null, twoStage.getX(), twoStage.getY(), twoStage.getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.BLOCKS, 0.9F, 1.2F);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(BURNING_TAG, burning);
        tag.putInt(ENTRY_DIR_TAG, entryDir);
        tag.putLong(START_TIME_TAG, startGameTime);
        tag.putBoolean(ACTIVATED_CENTER_TAG, activatedCenter);
        if (ownerUuid != null) {
            tag.putUUID(OWNER_TAG, ownerUuid);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burning = tag.getBoolean(BURNING_TAG);
        entryDir = tag.contains(ENTRY_DIR_TAG) ? tag.getInt(ENTRY_DIR_TAG) : -1;
        startGameTime = tag.getLong(START_TIME_TAG);
        activatedCenter = tag.getBoolean(ACTIVATED_CENTER_TAG);
        ownerUuid = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
