package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.IronBasinBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import io.github.ctnstudio.ringingoodfortune.events.EntityMotionEvents;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.entity.BasinHeadLandingUtil;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class FireworkCarrierEntity extends PhysicsPropEntity {
    private static final double CONTACT_MARGIN = 0.1;

    protected FireworkCarrierEntity(EntityType<? extends FireworkCarrierEntity> type, Level level) {
        super(type, level);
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
        OrientedBox top = BasinHeadLandingUtil.riderZone(carrierBox, -0.05, CONTACT_MARGIN);
        if (blockTop != null) {
            double difference = blockTop.getY() - BasinHeadLandingUtil.topCenter(carrierBox).y;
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
                positionRider(basin);
            }
        }
    }

    protected final boolean moveInFlight(ServerLevel server, Vec3 movement) {
        Vec3 oldPosition = position();
        OrientedBox oldTop = BasinHeadLandingUtil.riderZone(EntityContactBoxes.at(this), -0.05, CONTACT_MARGIN);
        move(MoverType.SELF, movement);
        OrientedBox newTop = BasinHeadLandingUtil.riderZone(EntityContactBoxes.at(this), -0.05, CONTACT_MARGIN);
        if (movement.y <= 0.0 || newTop.center().y < oldTop.center().y || carriedBasin() != null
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
        if (caught && verticalCollision && !verticalCollisionBelow) {
            Vec3 velocity = getDeltaMovement();
            setDeltaMovement(velocity.x, movement.y, velocity.z);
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
        Vec3 up = BasinHeadLandingUtil.upAxis(topStart);
        double startGap = bottomStart.center().subtract(topStart.center()).dot(up);
        double endGap = bottomEnd.center().subtract(topEnd.center()).dot(up);
        if (startGap < -CONTACT_MARGIN || endGap >= startGap
                || !bounds.intersects(BasinHeadLandingUtil.sweptBounds(bottomStart, bottomEnd))) {
            return Double.POSITIVE_INFINITY;
        }
        return topStart.sweep(topEnd, bottomStart, bottomEnd);
    }

    private boolean attachBasin(FlyingBasinEntity basin) {
        if (isRemoved() || !basin.startRiding(this) || !hasValidBasin(basin)) {
            return false;
        }
        basin.setDeltaMovement(Vec3.ZERO);
        basin.setAngularVelocity(0.0F, 0.0F, 0.0F);
        basin.setAirborne(false);
        positionRider(basin);
        return true;
    }

    private boolean hasValidBasin(FlyingBasinEntity basin) {
        return isAlive() && isAddedToLevel() && basin.isAlive() && basin.isAddedToLevel()
                && basin.level() == level() && basin.getVehicle() == this && hasPassenger(basin);
    }

    public final @Nullable FlyingBasinEntity carriedBasin() {
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof FlyingBasinEntity basin) {
                return basin;
            }
        }
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof FlyingBasinEntity && carriedBasin() == null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (passenger instanceof FlyingBasinEntity basin) {
            Vec3 top = BasinHeadLandingUtil.topCenter(EntityContactBoxes.at(this));
            Vec3 bottomOffset = BasinHeadLandingUtil.bottomCenter(EntityContactBoxes.at(basin)).subtract(basin.position());
            Vec3 position = top.subtract(bottomOffset);
            if (!(level() instanceof ServerLevel server) || server.hasChunkAt(BlockPos.containing(position))) {
                move.accept(basin, position.x, position.y, position.z);
            }
        } else {
            super.positionRider(passenger, move);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        RemovalReason reason = getRemovalReason();
        if (level() instanceof ServerLevel && passenger instanceof FlyingBasinEntity basin && !basin.isRemoved()
                && reason != RemovalReason.UNLOADED_TO_CHUNK && reason != RemovalReason.UNLOADED_WITH_PLAYER) {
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
