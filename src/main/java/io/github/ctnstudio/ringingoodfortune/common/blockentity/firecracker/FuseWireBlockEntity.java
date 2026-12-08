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
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class FuseWireBlockEntity extends BlockEntity {
    private static final String BURNING_TAG = "Burning";
    private static final String ENTRY_DIR_TAG = "EntryDir";
    private static final String PRIMARY_DIR_TAG = "PrimaryDir";
    private static final String PRIMARY_OFFSET_TAG = "PrimaryOffset";
    private static final String ELAPSED_TICKS_TAG = "ElapsedTicks";
    private static final String ACTIVATED_CENTER_TAG = "ActivatedCenter";
    private static final String PROPAGATED_MASK_TAG = "PropagatedMask";
    private static final String OWNER_TAG = "Owner";

    private boolean burning;
    /** >=0 表示从该水平方向边缘传入；-1 表示玩家手动落点/中心点燃 */
    private int entryDir = -1;
    /** 手动落点点燃时落点所在主臂方向（-1 表示中心点燃） */
    private int primaryDir = -1;
    /** 手动落点距中心的偏移 [0, 0.45] */
    private float primaryOffset;
    /** 服务端已燃烧刻度（用于零时钟差同步给客户端） */
    private int elapsedTicks;
    private boolean activatedCenter;
    private int propagatedMask;
    @Nullable
    private UUID ownerUuid;

    // 客户端本地时钟锚点：消除 C/S gameTime 偏移与包延迟导致的动画跳变
    private int clientSyncElapsed;
    private long clientSyncGameTime = -1L;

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

    @Nullable
    public Direction getPrimaryDirection() {
        return primaryDir >= 0 && primaryDir < 4 ? Direction.from2DDataValue(primaryDir) : null;
    }

    public float getPrimaryOffset() {
        return primaryOffset;
    }

    public int getTierBurnTicks() {
        return getBlockState().getBlock() instanceof FuseWireBlock wire
                ? wire.tier().burnTicks() : FuseWireBlock.Tier.STANDARD.burnTicks();
    }

    public static float armLength(RedstoneSide side) {
        return switch (side) {
            case NONE -> 0.0F;
            case SIDE -> 0.5F;
            case UP -> 1.5F;
        };
    }

    public RedstoneSide sideFor(Direction dir) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof FuseWireBlock)) {
            return RedstoneSide.NONE;
        }
        return state.getValue(FuseWireBlock.propertyFor(dir));
    }

    /** 火焰抵达方块中心点的时间（tick） */
    public float centerArriveTicks() {
        float tierTicks = Math.max(1, getTierBurnTicks());
        Direction entry = getEntryDirection();
        if (entry != null) {
            float inLen = armLength(sideFor(entry));
            return (inLen > 0.0F ? inLen : 0.5F) * tierTicks;
        }
        if (getPrimaryDirection() != null) {
            return primaryOffset * tierTicks;
        }
        return 0.0F;
    }

    /** 火焰抵达指定连通臂外端的时间（tick）；未连接返回 -1 */
    public float armArriveTicks(Direction dir) {
        RedstoneSide side = sideFor(dir);
        if (side == RedstoneSide.NONE) {
            return -1.0F;
        }
        float tierTicks = Math.max(1, getTierBurnTicks());
        float len = armLength(side);
        Direction entry = getEntryDirection();
        if (entry != null) {
            if (dir == entry) {
                return -1.0F;
            }
            return centerArriveTicks() + len * tierTicks;
        }
        Direction primary = getPrimaryDirection();
        if (primary != null && dir == primary) {
            return Math.max(0.05F, len - primaryOffset) * tierTicks;
        }
        return centerArriveTicks() + len * tierTicks;
    }

    /** 本格完全烧尽所需的总时间（tick） */
    public float totalBurnTicks() {
        float maxTicks = centerArriveTicks();
        boolean anyArm = false;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            float arrive = armArriveTicks(dir);
            if (arrive >= 0.0F) {
                anyArm = true;
                maxTicks = Math.max(maxTicks, arrive);
            }
        }
        if (!anyArm && maxTicks <= 0.0F) {
            maxTicks = Math.max(2.0F, getTierBurnTicks() * 0.5F);
        }
        return Math.max(1.0F, maxTicks);
    }

    /** 客户端平滑插值后的当前已燃烧刻度（与服务端 elapsedTicks 严格对齐） */
    public float clientElapsedTicks(long clientGameTime, float partialTick) {
        if (!burning) {
            return 0.0F;
        }
        if (clientSyncGameTime < 0L) {
            clientSyncGameTime = clientGameTime;
        }
        long delta = Math.max(0L, clientGameTime - clientSyncGameTime);
        return Mth.clamp(clientSyncElapsed + delta + partialTick, 0.0F, totalBurnTicks());
    }

    public boolean startBurningFromEdge(ServerLevel server, @Nullable Direction entry, @Nullable UUID owner) {
        if (burning) {
            return false;
        }
        this.burning = true;
        this.entryDir = entry != null && entry.getAxis().isHorizontal() ? entry.get2DDataValue() : -1;
        this.primaryDir = -1;
        this.primaryOffset = 0.0F;
        this.elapsedTicks = 0;
        this.activatedCenter = false;
        this.propagatedMask = this.entryDir >= 0 ? (1 << this.entryDir) : 0;
        this.ownerUuid = owner;
        return commitLitState(server);
    }

    public boolean startBurningAtPoint(ServerLevel server, float hitX, float hitZ, @Nullable UUID owner) {
        if (burning) {
            return false;
        }
        Direction bestDir = null;
        float bestProj = 0.06F;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (sideFor(dir) == RedstoneSide.NONE) {
                continue;
            }
            float proj = (hitX - 0.5F) * dir.getStepX() + (hitZ - 0.5F) * dir.getStepZ();
            if (proj > bestProj) {
                bestProj = proj;
                bestDir = dir;
            }
        }
        this.burning = true;
        this.entryDir = -1;
        this.primaryDir = bestDir != null ? bestDir.get2DDataValue() : -1;
        this.primaryOffset = bestDir != null ? Mth.clamp(bestProj, 0.0F, 0.45F) : 0.0F;
        this.elapsedTicks = 0;
        this.activatedCenter = false;
        this.propagatedMask = 0;
        this.ownerUuid = owner;
        return commitLitState(server);
    }

    private boolean commitLitState(ServerLevel server) {
        BlockState oldState = getBlockState();
        BlockState litState = oldState.setValue(FuseWireBlock.LIT, true);
        // 仅同步客户端（不触发邻格方块更新重算连接），并在客户端直接接收最新 BE 数据
        server.setBlock(worldPosition, litState, Block.UPDATE_CLIENTS);
        setChanged();
        server.sendBlockUpdated(worldPosition, oldState, litState, Block.UPDATE_CLIENTS);
        return true;
    }

    public void tickServer(ServerLevel server) {
        if (!burning || isRemoved()) {
            return;
        }
        elapsedTicks++;

        if (!activatedCenter && elapsedTicks >= centerArriveTicks()) {
            activatedCenter = true;
            activateCenterTargets(server);
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bit = 1 << dir.get2DDataValue();
            if ((propagatedMask & bit) != 0) {
                continue;
            }
            float arrive = armArriveTicks(dir);
            if (arrive >= 0.0F && elapsedTicks >= arrive) {
                propagatedMask |= bit;
                propagateDirection(server, dir);
            }
        }

        if (elapsedTicks >= totalBurnTicks()) {
            finishAndRemove(server);
        }
    }

    private void propagateDirection(ServerLevel server, Direction dir) {
        RedstoneSide side = sideFor(dir);
        BlockPos sidePos = worldPosition.relative(dir);
        boolean openAbove = !FuseWireBlock.isConductor(server, worldPosition.above());

        // 1) 同层目标或引线
        activateTargetBlock(server, sidePos);
        if (igniteNeighborWire(server, sidePos, dir.getOpposite())) {
            return;
        }

        // 2) 上爬 1 格（UP 且上方无完整阻挡方块）
        if (side == RedstoneSide.UP && openAbove) {
            BlockPos upPos = sidePos.above();
            activateTargetBlock(server, upPos);
            igniteNeighborWire(server, upPos, dir.getOpposite());
        }

        // 3) 下探 1 格（侧方无完整阻挡方块）
        if (!FuseWireBlock.isConductor(server, sidePos)) {
            BlockPos downPos = sidePos.below();
            activateTargetBlock(server, downPos);
            igniteNeighborWire(server, downPos, dir.getOpposite());
        }
    }

    private boolean igniteNeighborWire(ServerLevel server, BlockPos nextPos, Direction entryFrom) {
        if (!server.hasChunkAt(nextPos)) {
            return false;
        }
        BlockState nextState = server.getBlockState(nextPos);
        if (nextState.getBlock() instanceof FuseWireBlock && !nextState.getValue(FuseWireBlock.LIT)) {
            return FuseWireBlock.ignite(server, nextPos, entryFrom, ownerUuid);
        }
        return false;
    }

    private void finishAndRemove(ServerLevel server) {
        if (!activatedCenter) {
            activatedCenter = true;
            activateCenterTargets(server);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bit = 1 << dir.get2DDataValue();
            if ((propagatedMask & bit) == 0 && sideFor(dir) != RedstoneSide.NONE) {
                propagatedMask |= bit;
                propagateDirection(server, dir);
            }
        }
        burning = false;
        if (server.removeBlock(worldPosition, false)) {
            server.sendParticles(ParticleTypes.SMOKE,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.08, worldPosition.getZ() + 0.5,
                    4, 0.14, 0.04, 0.14, 0.01);
        }
    }

    private void activateCenterTargets(ServerLevel server) {
        activateTargetBlock(server, worldPosition.above());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (sideFor(dir) == RedstoneSide.NONE) {
                activateTargetBlock(server, worldPosition.relative(dir));
            }
        }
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
        tag.putInt(PRIMARY_DIR_TAG, primaryDir);
        tag.putFloat(PRIMARY_OFFSET_TAG, primaryOffset);
        tag.putInt(ELAPSED_TICKS_TAG, elapsedTicks);
        tag.putBoolean(ACTIVATED_CENTER_TAG, activatedCenter);
        tag.putInt(PROPAGATED_MASK_TAG, propagatedMask);
        if (ownerUuid != null) {
            tag.putUUID(OWNER_TAG, ownerUuid);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burning = tag.getBoolean(BURNING_TAG);
        entryDir = tag.contains(ENTRY_DIR_TAG) ? tag.getInt(ENTRY_DIR_TAG) : -1;
        primaryDir = tag.contains(PRIMARY_DIR_TAG) ? tag.getInt(PRIMARY_DIR_TAG) : -1;
        primaryOffset = tag.contains(PRIMARY_OFFSET_TAG) ? tag.getFloat(PRIMARY_OFFSET_TAG) : 0.0F;
        elapsedTicks = tag.getInt(ELAPSED_TICKS_TAG);
        activatedCenter = tag.getBoolean(ACTIVATED_CENTER_TAG);
        propagatedMask = tag.getInt(PROPAGATED_MASK_TAG);
        ownerUuid = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;

        clientSyncElapsed = elapsedTicks;
        clientSyncGameTime = level != null ? level.getGameTime() : -1L;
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
