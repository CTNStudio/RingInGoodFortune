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
import java.util.Arrays;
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
    private static final String ARM_ENTRY_TICKS_TAG = "ArmEntryTicks";
    private static final String PRIMARY_DIR_TAG = "PrimaryDir";
    private static final String PRIMARY_OFFSET_TAG = "PrimaryOffset";
    private static final String ELAPSED_TICKS_TAG = "ElapsedTicks";
    private static final String ACTIVATED_CENTER_TAG = "ActivatedCenter";
    private static final String PROPAGATED_MASK_TAG = "PropagatedMask";
    private static final String OWNER_TAG = "Owner";

    private boolean burning;
    /** 4 个水平方向各自的边缘入火时刻（elapsedTicks）；-1 表示未从该臂外端入火 */
    private final int[] armEntryTicks = {-1, -1, -1, -1};
    /** 手动落点点燃时落点所在主臂方向（-1 表示非主臂偏移点燃） */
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

    public int getArmEntryTick(Direction dir) {
        return dir.getAxis().isHorizontal() ? armEntryTicks[dir.get2DDataValue()] : -1;
    }

    public boolean hasAnyEdgeEntry() {
        for (int t : armEntryTicks) {
            if (t >= 0) {
                return true;
            }
        }
        return false;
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

    /** 火焰抵达方块中心点的最早时间（tick） */
    public float centerArriveTicks() {
        float tierTicks = Math.max(1, getTierBurnTicks());
        if (getPrimaryDirection() != null) {
            return primaryOffset * tierTicks;
        }
        float earliest = Float.POSITIVE_INFINITY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int entryTick = armEntryTicks[dir.get2DDataValue()];
            if (entryTick >= 0) {
                float len = armLength(sideFor(dir));
                float arrive = entryTick + (len > 0.0F ? len : 0.5F) * tierTicks;
                earliest = Math.min(earliest, arrive);
            }
        }
        return Float.isFinite(earliest) ? earliest : 0.0F;
    }

    /** 火焰从中心或落点抵达指定连通臂外端的时间（tick）；若该臂已从外端进火或未连接则返回 -1 */
    public float armOutwardArriveTicks(Direction dir) {
        RedstoneSide side = sideFor(dir);
        if (side == RedstoneSide.NONE || armEntryTicks[dir.get2DDataValue()] >= 0) {
            return -1.0F;
        }
        float tierTicks = Math.max(1, getTierBurnTicks());
        float len = armLength(side);
        Direction primary = getPrimaryDirection();
        if (primary != null && dir == primary) {
            return Math.max(0.05F, len - primaryOffset) * tierTicks;
        }
        return centerArriveTicks() + len * tierTicks;
    }

    /** 指定连通臂完全烧尽的时间（支持单端进火、双端对烧汇合、落点双向烧） */
    public float armFinishTicks(Direction dir) {
        RedstoneSide side = sideFor(dir);
        if (side == RedstoneSide.NONE) {
            return -1.0F;
        }
        float tierTicks = Math.max(1, getTierBurnTicks());
        float len = armLength(side);
        int entryTick = armEntryTicks[dir.get2DDataValue()];
        float centerTicks = centerArriveTicks();
        if (entryTick >= 0) {
            float inwardOnly = entryTick + len * tierTicks;
            if (centerTicks < inwardOnly) {
                // 中心已点燃：外端向内 + 中心向外在中途汇合
                return (entryTick + centerTicks + len * tierTicks) * 0.5F;
            }
            return inwardOnly;
        }
        return armOutwardArriveTicks(dir);
    }

    /** 本格完全烧尽所需的总时间（tick） */
    public float totalBurnTicks() {
        float maxTicks = centerArriveTicks();
        boolean anyArm = false;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            float finish = armFinishTicks(dir);
            if (finish >= 0.0F) {
                anyArm = true;
                maxTicks = Math.max(maxTicks, finish);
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
            return entry != null && addEdgeEntry(server, entry);
        }
        this.burning = true;
        Arrays.fill(this.armEntryTicks, -1);
        this.primaryDir = -1;
        this.primaryOffset = 0.0F;
        this.elapsedTicks = 0;
        this.activatedCenter = false;
        this.propagatedMask = 0;
        if (entry != null && entry.getAxis().isHorizontal()) {
            int idx = entry.get2DDataValue();
            this.armEntryTicks[idx] = 0;
            this.propagatedMask |= (1 << idx);
        }
        this.ownerUuid = owner;
        return commitLitState(server);
    }

    /** 闭环/多路汇聚时：向已燃烧的引线追加另一条臂的边缘入火，实现双端同时相向燃烧 */
    public boolean addEdgeEntry(ServerLevel server, Direction entry) {
        if (!burning || isRemoved() || !entry.getAxis().isHorizontal()) {
            return false;
        }
        int idx = entry.get2DDataValue();
        if (sideFor(entry) == RedstoneSide.NONE || armEntryTicks[idx] >= 0) {
            return false;
        }
        armEntryTicks[idx] = elapsedTicks;
        propagatedMask |= (1 << idx);
        setChanged();
        BlockState state = getBlockState();
        server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        return true;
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
        Arrays.fill(this.armEntryTicks, -1);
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
            float arrive = armOutwardArriveTicks(dir);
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

        activateTargetBlock(server, sidePos);
        if (igniteNeighborWire(server, sidePos, dir.getOpposite())) {
            return;
        }

        if (side == RedstoneSide.UP && openAbove) {
            BlockPos upPos = sidePos.above();
            activateTargetBlock(server, upPos);
            igniteNeighborWire(server, upPos, dir.getOpposite());
        }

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
        if (nextState.getBlock() instanceof FuseWireBlock) {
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
            if ((propagatedMask & bit) == 0 && sideFor(dir) != RedstoneSide.NONE
                    && armEntryTicks[dir.get2DDataValue()] < 0) {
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
        // 比引线方块碰撞体大 0.1 的激活范围
        AABB activationBox = getBlockState().getShape(server, worldPosition).bounds().move(worldPosition).inflate(0.1);
        List<Entity> entities = server.getEntities((Entity) null, activationBox, Entity::isAlive);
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
        tag.putIntArray(ARM_ENTRY_TICKS_TAG, armEntryTicks);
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
        Arrays.fill(armEntryTicks, -1);
        int[] savedEntries = tag.getIntArray(ARM_ENTRY_TICKS_TAG);
        for (int i = 0; i < Math.min(4, savedEntries.length); i++) {
            armEntryTicks[i] = savedEntries[i];
        }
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
