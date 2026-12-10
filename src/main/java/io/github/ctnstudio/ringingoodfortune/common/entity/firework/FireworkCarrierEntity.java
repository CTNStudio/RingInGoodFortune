package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import io.github.ctnstudio.ringingoodfortune.events.EntityMotionEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.entity.BasinHeadLandingUtil;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FireworkFlightUtil;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FuseExposure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public abstract class FireworkCarrierEntity extends PhysicsPropEntity {
    private static final double CONTACT_MARGIN = 0.1;
    private static final double MOUTH_CONTACT_DEPTH = 0.04;
    private static final String FUSE_EXPOSED_TAG = "FuseEnvironmentExposed";
    private static final String FIREWORKS_TAG = "InheritedFireworks";
    private static final long UNSET_CHAIN_DETONATE_TICK = Long.MIN_VALUE;
    private static final String CHAIN_DETONATE_TICK_TAG = "ChainDetonateTick";
    private static final EntityDataAccessor<Boolean> WATERPROOF =
            SynchedEntityData.defineId(FireworkCarrierEntity.class, EntityDataSerializers.BOOLEAN);
    private boolean fuseEnvironmentExposed;
    private long chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;
    private @Nullable Fireworks inheritedFireworks;
    private @Nullable FlyingBasinEntity supportedBasin;
    private int customTntSourceId;
    private long customTntImpulseTick = Long.MIN_VALUE;

    protected FireworkCarrierEntity(EntityType<? extends FireworkCarrierEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WATERPROOF, false);
    }

    public abstract boolean isIgnited();

    public abstract int getFuseTicks();

    public final boolean isWaterproof() {
        return entityData.get(WATERPROOF);
    }

    public final void setWaterproof(boolean waterproof) {
        entityData.set(WATERPROOF, waterproof);
    }

    protected final InteractionResult tryInteractWaxing(Player player, InteractionHand hand) {
        if (isIgnited()) {
            return InteractionResult.PASS;
        }
        return PropInteractionUtil.tryWaxOrUnwax(this, player, hand, isWaterproof(), this::setWaterproof);
    }

    public final @Nullable Fireworks getFireworks() {
        return inheritedFireworks;
    }

    public final void setFireworks(@Nullable Fireworks fireworks) {
        this.inheritedFireworks = fireworks;
    }

    public final List<FireworkExplosion> inheritedExplosions() {
        return inheritedFireworks == null ? List.of() : inheritedFireworks.explosions();
    }

    protected final int flightDurationBonusTicks(int ticksPerExtraLevel) {
        if (inheritedFireworks == null || inheritedFireworks.flightDuration() <= 1) {
            return 0;
        }
        return (inheritedFireworks.flightDuration() - 1) * ticksPerExtraLevel;
    }

    protected final ItemStack recoverCoating(ItemStack stack) {
        if (isWaterproof()) {
            stack.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
        }
        if (inheritedFireworks != null) {
            stack.set(DataComponents.FIREWORKS, inheritedFireworks);
        }
        return stack;
    }

    protected abstract void clearBurningFuse();

    protected final void resetFuseExposure() {
        fuseEnvironmentExposed = false;
    }

    protected final void armChainDetonation(ServerLevel server) {
        long targetTick = FuseState.now(server) + FuseState.DEFAULT_BLAST_DURATION;
        if (!isChainDetonationScheduled() || targetTick < chainDetonateTick) {
            chainDetonateTick = targetTick;
        }
        fuseEnvironmentExposed = true;
    }

    protected final boolean isChainDetonationScheduled() {
        return chainDetonateTick != UNSET_CHAIN_DETONATE_TICK;
    }

    protected final boolean isChainDetonationDue(ServerLevel server) {
        return isChainDetonationScheduled() && FuseState.now(server) >= chainDetonateTick;
    }

    protected final void clearChainDetonation() {
        chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;
    }

    public final boolean splashFuse(ServerLevel server, float chance) {
        if (!isIgnited() || getFuseTicks() <= 0 || isWaterproof() || !FuseExposure.roll(server, chance, position())) {
            return false;
        }
        resetFuseExposure();
        clearBurningFuse();
        clearChainDetonation();
        return true;
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel) {
            for (Entity passenger : getPassengers()) {
                if (passenger instanceof FlyingBasinEntity basin) {
                    basin.stopRiding();
                    if (basin.getVehicle() == null) {
                        attachBasin(basin);
                    }
                }
            }
        }
        super.tick();
        if (level() instanceof ServerLevel server && !isRemoved() && isIgnited() && getFuseTicks() > 0
                && !isWaterproof() && !isChainDetonationScheduled()) {
            float chance = FuseExposure.exposure(server, position(), getBoundingBox());
            if (chance > 0.0F && !fuseEnvironmentExposed) {
                fuseEnvironmentExposed = true;
                splashFuse(server, chance);
            } else if (chance == 0.0F) {
                resetFuseExposure();
            }
        }
    }

    public final void markTntImpulse(PrimedTnt source) {
        customTntSourceId = source.getId();
        customTntImpulseTick = level().getGameTime();
    }

    public final boolean hasTntImpulse(PrimedTnt source) {
        return customTntSourceId == source.getId() && customTntImpulseTick == level().getGameTime();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setWaterproof(tag.getBoolean("HoneycombWaterproof"));
        fuseEnvironmentExposed = tag.getBoolean(FUSE_EXPOSED_TAG);
        chainDetonateTick = tag.contains(CHAIN_DETONATE_TICK_TAG, Tag.TAG_LONG)
                ? tag.getLong(CHAIN_DETONATE_TICK_TAG) : UNSET_CHAIN_DETONATE_TICK;
        inheritedFireworks = tag.contains(FIREWORKS_TAG)
                ? Fireworks.CODEC.parse(NbtOps.INSTANCE, tag.get(FIREWORKS_TAG)).result().orElse(null)
                : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (isWaterproof()) {
            tag.putBoolean("HoneycombWaterproof", true);
        }
        tag.putBoolean(FUSE_EXPOSED_TAG, fuseEnvironmentExposed);
        if (isChainDetonationScheduled()) {
            tag.putLong(CHAIN_DETONATE_TICK_TAG, chainDetonateTick);
        }
        if (inheritedFireworks != null) {
            Fireworks.CODEC.encodeStart(NbtOps.INSTANCE, inheritedFireworks).result()
                    .ifPresent(encoded -> tag.put(FIREWORKS_TAG, encoded));
        }
    }

    protected final Vec3 flightDirection() {
        return FireworkFlightUtil.direction(EntityContactBoxes.rotation(this, 1.0F));
    }

    protected final Vec3 barrelPoint(double height) {
        return EntityContactBoxes.localToWorldPosition(this, new Vec3(0.0, height, 0.0), 1.0F);
    }

    protected final void addLocalParticle(ParticleOptions particle, Vec3 origin, Vec3 velocity) {
        level().addParticle(particle, origin.x, origin.y, origin.z, velocity.x, velocity.y, velocity.z);
    }

    protected final Vec3 exhaustSpread(double amount) {
        return EntityContactBoxes.localToWorldVector(this,
                new Vec3(random.nextGaussian() * amount, 0.0, random.nextGaussian() * amount), 1.0F);
    }

    protected final void sendBurstVisual(ServerLevel server, Vec3 position, boolean large) {
        PacketDistributor.sendToPlayersTrackingChunk(server, new ChunkPos(BlockPos.containing(position)),
                new FireworkBurstPayload(position, large, inheritedExplosions()));
    }

    public final boolean replaceBlockAndClaimBasin(ServerLevel server, BlockPos pos, BlockState original) {
        if (!server.addFreshEntity(this)) {
            return false;
        }
        if (!isRemoved() && server.getBlockState(pos) == original) {
            claimBasin(pos.above());
        }
        if (isRemoved() || server.getBlockState(pos) != original || !server.removeBlock(pos, false)) {
            discard();
            return false;
        }
        return true;
    }

    protected final void claimBasin() {
        claimBasin(null);
    }

    private void claimBasin(@Nullable BlockPos blockTop) {
        if (!(level() instanceof ServerLevel server) || !isAddedToLevel() || isRemoved() || carriedBasin() != null) {
            return;
        }
        OrientedBox carrierBox = EntityContactBoxes.at(this);
        OrientedBox top = mouthZone(carrierBox);
        if (blockTop != null) {
            double difference = blockTop.getY() - mouthCenter(carrierBox).y;
            OrientedBox originalTop = BasinHeadLandingUtil.shifted(top, new Vec3(0.0, difference, 0.0));
            if (catchBasin(server, originalTop, originalTop)) {
                return;
            }
        }
        catchBasin(server, top, top);
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        super.move(type, movement);
        if (level() instanceof ServerLevel) {
            FlyingBasinEntity basin = carriedBasin();
            if (basin != null) {
                updateBasinSupport(basin);
            }
        }
    }

    protected final boolean moveInFlight(ServerLevel server, Vec3 movement) {
        Vec3 oldPosition = position();
        OrientedBox oldTop = mouthZone(EntityContactBoxes.at(this));
        move(MoverType.SELF, movement);
        OrientedBox newTop = mouthZone(EntityContactBoxes.at(this));
        Vec3 axis = oldTop.axisY();
        if (movement.dot(axis) <= 0.0 || newTop.center().subtract(oldTop.center()).dot(axis) < 0.0 || carriedBasin() != null
                || level() != server || !BasinHeadLandingEvents.isContinuous(this, oldPosition)) {
            return false;
        }

        boolean caught = catchBasin(server, oldTop, newTop);
        if (!caught) {
            Vec3 endPosition = position();
            BasinHeadLandingEvents.queueCarrierCatch(server, () -> {
                if (isAlive() && level() == server && carriedBasin() == null && position().equals(endPosition)) {
                    catchBasin(server, oldTop, newTop);
                }
            });
        }
        if (caught && (horizontalCollision || verticalCollision)) {
            Vec3 remainder = movement.subtract(position().subtract(oldPosition));
            AABB remainingPath = getBoundingBox().expandTowards(remainder);
            if (server.getBlockCollisions(this, remainingPath).iterator().hasNext()
                    || !server.noCollision(this, getBoundingBox().move(remainder))) {
                return false;
            }
            setDeltaMovement(movement);
        }
        return caught;
    }

    private boolean catchBasin(ServerLevel server, OrientedBox topStart, OrientedBox topEnd) {
        AABB bounds = BasinHeadLandingUtil.sweptBounds(topStart, topEnd);
        var candidates = new LinkedHashSet<>(server.getEntitiesOfClass(FlyingBasinEntity.class,
                bounds.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN)));
        if (topStart != topEnd) {
            candidates.addAll(BasinHeadLandingEvents.movingBasins(server, bounds));
        }
        return candidates.stream().filter(basin -> basin.isAlive() && basin.level() == server
                        && !basin.isPassenger() && !basin.isGlued() && !basin.isAirborne() && !basin.wasReleasedThisTick()
                        && !EntityMotionEvents.isDiscontinuous(server, basin))
                .map(basin -> Map.entry(basin, catchTime(server, topStart, topEnd, bounds, basin)))
                .filter(candidate -> Double.isFinite(candidate.getValue()))
                .sorted(Map.Entry.<FlyingBasinEntity, Double>comparingByValue()
                        .thenComparingDouble(candidate -> candidate.getKey().distanceToSqr(this)))
                .anyMatch(candidate -> attachBasin(candidate.getKey()));
    }

    private double catchTime(ServerLevel server, OrientedBox topStart, OrientedBox topEnd, AABB bounds, FlyingBasinEntity basin) {
        OrientedBox basinEnd = EntityContactBoxes.at(basin);
        OrientedBox bottomEnd = BasinHeadLandingUtil.faceLayer(basinEnd, false);
        if (topStart == topEnd) {
            return topEnd.intersects(bottomEnd) ? 0.0 : Double.POSITIVE_INFINITY;
        }

        OrientedBox basinStart = BasinHeadLandingEvents.startBox(server, basin, basinEnd);
        if (basinStart == null) {
            return topEnd.intersects(bottomEnd) ? 1.0 : Double.POSITIVE_INFINITY;
        }
        OrientedBox bottomStart = BasinHeadLandingUtil.faceLayer(basinStart, false);
        Vec3 up = topStart.axisY();
        double startGap = bottomStart.center().subtract(topStart.center()).dot(up);
        double endGap = bottomEnd.center().subtract(topEnd.center()).dot(up);
        if (startGap < -CONTACT_MARGIN || endGap >= startGap
                || !bounds.intersects(BasinHeadLandingUtil.sweptBounds(bottomStart, bottomEnd))) {
            return Double.POSITIVE_INFINITY;
        }
        return topStart.sweep(topEnd, bottomStart, bottomEnd);
    }

    private boolean attachBasin(FlyingBasinEntity basin) {
        if (!isAlive() || carriedBasin() != null || !basin.isAlive() || basin.isPassenger() || basin.level() != level()) {
            return false;
        }
        basin.setTopSupport(this);
        supportedBasin = basin;
        basin.setDeltaMovement(Vec3.ZERO);
        basin.setAngularVelocity(0.0F, 0.0F, 0.0F);
        basin.setAirborne(false);
        if (!updateBasinSupport(basin)) {
            return false;
        }
        return hasValidBasin(basin);
    }

    private boolean hasValidBasin(FlyingBasinEntity basin) {
        return isAlive() && isAddedToLevel() && basin.isAlive() && basin.isAddedToLevel()
                && basin.level() == level() && basin.hasTopSupport(this);
    }

    public final @Nullable FlyingBasinEntity carriedBasin() {
        return supportedBasin != null && hasValidBasin(supportedBasin) ? supportedBasin : null;
    }

    @Override
    protected boolean supportsPropTop() {
        return isAlive();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !(passenger instanceof FlyingBasinEntity) && super.canAddPassenger(passenger);
    }

    private boolean updateBasinSupport(FlyingBasinEntity basin) {
        if (basin.followTopSupport(this)) {
            return true;
        }
        basin.setTopSupport(null);
        supportedBasin = null;
        return false;
    }

    @Override
    public void remove(RemovalReason reason) {
        FlyingBasinEntity basin = carriedBasin();
        if (level() instanceof ServerLevel && basin != null && reason.shouldDestroy()) {
            basin.setTopSupport(null);
            basin.onFireworkReleased(getDeltaMovement());
        }
        super.remove(reason);
    }

    private static Vec3 mouthCenter(OrientedBox carrier) {
        return carrier.center().add(carrier.axisY().scale(carrier.halfExtents().y));
    }

    private static OrientedBox mouthZone(OrientedBox carrier) {
        Vec3 half = carrier.halfExtents();
        Vec3 center = mouthCenter(carrier).add(carrier.axisY().scale((CONTACT_MARGIN - MOUTH_CONTACT_DEPTH) * 0.5));
        return new OrientedBox(center,
                new Vec3(half.x - 0.05, (CONTACT_MARGIN + MOUTH_CONTACT_DEPTH) * 0.5, half.z - 0.05),
                carrier.axisX(), carrier.axisY(), carrier.axisZ());
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        RemovalReason reason = getRemovalReason();
        if (level() instanceof ServerLevel && passenger instanceof FlyingBasinEntity basin && !basin.isRemoved()
                && reason != null && reason.shouldDestroy()) {
            basin.onFireworkReleased(getDeltaMovement());
        }
    }
}
