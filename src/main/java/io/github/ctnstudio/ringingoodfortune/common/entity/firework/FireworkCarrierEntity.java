package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.block.firecracker.IronBasinBlock;
import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.registry.ModEntityTypes;
import java.util.Comparator;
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
    private static final double MIN_TOP_OVERLAP = 0.05;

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
        double entityTop = getBoundingBox().maxY;
        if (blockTop != null && catchBasin(server, blockTop.getY(), blockTop.getY())) {
            return;
        }
        if (!catchBasin(server, entityTop, entityTop) && blockTop != null) {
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
        double oldTop = getBoundingBox().maxY;
        move(MoverType.SELF, movement);
        double newTop = getBoundingBox().maxY;
        boolean caught = movement.y > 0.0 && newTop >= oldTop && carriedBasin() == null && catchBasin(server, oldTop, newTop);
        if (caught && verticalCollision && !verticalCollisionBelow) {
            Vec3 velocity = getDeltaMovement();
            setDeltaMovement(velocity.x, movement.y, velocity.z);
        }
        return caught;
    }

    private boolean catchBasin(ServerLevel server, double fromTop, double toTop) {
        AABB box = getBoundingBox();
        AABB search = new AABB(box.minX + MIN_TOP_OVERLAP, fromTop - CONTACT_MARGIN, box.minZ + MIN_TOP_OVERLAP,
                box.maxX - MIN_TOP_OVERLAP, toTop + CONTACT_MARGIN, box.maxZ - MIN_TOP_OVERLAP);
        return server.getEntitiesOfClass(FlyingBasinEntity.class, search, basin -> basin.isAlive()
                        && !basin.isPassenger() && !basin.isAirborne() && !basin.wasReleasedThisTick()
                        && basin.getY() >= fromTop - CONTACT_MARGIN && basin.getY() <= toTop + CONTACT_MARGIN)
                .stream().sorted(Comparator.comparingDouble(basin -> basin.distanceToSqr(this)))
                .anyMatch(this::attachBasin);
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
        if (passenger instanceof FlyingBasinEntity) {
            if (!(level() instanceof ServerLevel server) || server.hasChunkAt(blockPosition())) {
                move.accept(passenger, getX(), getBoundingBox().maxY, getZ());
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
