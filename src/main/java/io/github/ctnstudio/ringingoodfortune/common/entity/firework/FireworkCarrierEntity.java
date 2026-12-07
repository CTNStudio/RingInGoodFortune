package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.IronBasinBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import io.github.ctnstudio.ringingoodfortune.events.EntityMotionEvents;
import io.github.ctnstudio.ringingoodfortune.events.FireworkAimEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FireworkBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModDataComponents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.entity.BasinHeadLandingUtil;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FireworkFlightUtil;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.item.Items;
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
    private static final String MANUALLY_AIMED_TAG = "ManuallyAimed";
    private static final String FUSE_EXPOSED_TAG = "FuseEnvironmentExposed";
    private boolean manuallyAimed;
    private boolean honeycombWaterproof;
    private boolean fuseEnvironmentExposed;
    private @Nullable FlyingBasinEntity supportedBasin;
    private int customTntSourceId;
    private long customTntImpulseTick = Long.MIN_VALUE;

    protected FireworkCarrierEntity(EntityType<? extends FireworkCarrierEntity> type, Level level) {
        super(type, level);
    }

    public abstract boolean isIgnited();

    public abstract int getFuseTicks();

    public final boolean isWaterproof() {
        return honeycombWaterproof;
    }

    public final void setWaterproof(boolean waterproof) {
        honeycombWaterproof = waterproof;
    }

    protected final ItemStack recoverCoating(ItemStack stack) {
        if (honeycombWaterproof) {
            stack.set(ModDataComponents.HONEYCOMB_WATERPROOF.get(), true);
        }
        return stack;
    }

    protected abstract void clearBurningFuse();

    protected final void resetFuseExposure() {
        fuseEnvironmentExposed = false;
    }

    public final boolean splashFuse(ServerLevel server, float chance) {
        if (!isIgnited() || getFuseTicks() <= 0 || isWaterproof() || !FuseExposure.roll(server, chance, position())) {
            return false;
        }
        resetFuseExposure();
        clearBurningFuse();
        return true;
    }

    protected final InteractionResult aimWithStick(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !player.getMainHandItem().is(Items.STICK)) {
            return InteractionResult.PASS;
        }
        FireworkAimEvents.select(player, this);
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    protected final void aimOnSneakUse(Player player) {
        if (player.isShiftKeyDown()) {
            aimBarrel(player.getLookAngle());
        }
    }

    public final void aimBarrel(Vec3 direction) {
        if (level() instanceof ServerLevel && !isIgnited()) {
            manuallyAimed = true;
            setAngularVelocity(0.0F, 0.0F, 0.0F);
            setPhysicsRotation(FireworkFlightUtil.aim(direction));
            refreshContactGroundOffsetAtRest();
            FlyingBasinEntity basin = carriedBasin();
            if (basin != null) {
                updateBasinSupport(basin);
            }
        }
    }

    @Override
    protected final boolean shouldAlignRestingRotation() {
        return !manuallyAimed;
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
        if (manuallyAimed && level() instanceof ServerLevel && shouldSimulatePhysics()
                && (isAirborne() || getAngVelX() != 0.0F || getAngVelY() != 0.0F || getAngVelZ() != 0.0F
                || (!onGround() && getDeltaMovement().lengthSqr() > 0.0025))) {
            manuallyAimed = false;
        }
        super.tick();
        if (level() instanceof ServerLevel server && !isRemoved() && isIgnited() && getFuseTicks() > 0
                && !isWaterproof()) {
            float chance = FuseExposure.exposure(server, position(), getBoundingBox());
            if (chance > 0.0F && !fuseEnvironmentExposed) {
                fuseEnvironmentExposed = true;
                splashFuse(server, chance);
            } else if (chance == 0.0F) {
                resetFuseExposure();
            }
        }
    }

    @Override
    public boolean applyBlastImpulse(Vec3 position, float power, float upwardScale, float spinScale) {
        boolean applied = super.applyBlastImpulse(position, power, upwardScale, spinScale);
        if (applied) {
            manuallyAimed = false;
        }
        return applied;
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
        manuallyAimed = tag.getBoolean(MANUALLY_AIMED_TAG);
        honeycombWaterproof = tag.getBoolean("HoneycombWaterproof");
        fuseEnvironmentExposed = tag.getBoolean(FUSE_EXPOSED_TAG);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(MANUALLY_AIMED_TAG, manuallyAimed);
        if (honeycombWaterproof) {
            tag.putBoolean("HoneycombWaterproof", true);
        }
        tag.putBoolean(FUSE_EXPOSED_TAG, fuseEnvironmentExposed);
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
                new FireworkBurstPayload(position, large));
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
        if (!catchBasin(server, top, top) && blockTop != null) {
            convertBasinBlock(server, blockTop, this);
        }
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
                        && !basin.isPassenger() && !basin.isAirborne() && !basin.wasReleasedThisTick()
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

    public static boolean convertBasinBlock(ServerLevel server, BlockPos pos, @Nullable FireworkCarrierEntity carrier) {
        if (!server.hasChunkAt(pos)) {
            return false;
        }
        BlockState original = server.getBlockState(pos);
        if (!(original.getBlock() instanceof IronBasinBlock)) {
            return false;
        }
        FlyingBasinEntity basin = new FlyingBasinEntity(ModEntityTypes.FLYING_BASIN.get(), server);
        basin.setInverted(carrier == null);
        basin.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        if (!server.addFreshEntity(basin)) {
            return false;
        }
        if (basin.isRemoved() || (carrier != null && (!carrier.attachBasin(basin) || !carrier.hasValidBasin(basin)))
                || server.getBlockState(pos) != original || !server.removeBlock(pos, false)) {
            basin.discard();
            return false;
        }
        return true;
    }
}
