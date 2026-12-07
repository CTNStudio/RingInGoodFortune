package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FestivalFireworkEntity extends Entity {
    public static final int DEFAULT_FUSE_TICKS = 16;
    public static final int MAX_FLIGHT_TICKS = 36;
    private static final double LAUNCH_SPEED_Y = 0.72;
    private static final double ACCELERATION_Y = 0.035;
    private static final double MAX_SPEED_Y = 1.25;
    private static final double HORIZONTAL_DRIFT = 0.015;
    private static final double RENDER_DISTANCE_SQR = 16384.0;
    private static final String FUSE_TICKS_TAG = "FuseTicks";
    private static final String FLIGHT_TICKS_TAG = "FlightTicks";
    private static final String OWNER_TAG = "Owner";

    private static final EntityDataAccessor<Integer> FUSE_TICKS = SynchedEntityData.defineId(
            FestivalFireworkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIGHT_TICKS = SynchedEntityData.defineId(
            FestivalFireworkEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;

    public FestivalFireworkEntity(EntityType<? extends FestivalFireworkEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public void ignite(@Nullable UUID owner) {
        this.ownerUuid = owner;
        setFuseTicks(DEFAULT_FUSE_TICKS);
        setFlightTicks(0);
    }

    public int getFuseTicks() {
        return entityData.get(FUSE_TICKS);
    }

    public void setFuseTicks(int fuseTicks) {
        entityData.set(FUSE_TICKS, Math.max(0, fuseTicks));
    }

    public int getFlightTicks() {
        return entityData.get(FLIGHT_TICKS);
    }

    public void setFlightTicks(int flightTicks) {
        entityData.set(FLIGHT_TICKS, Math.max(0, flightTicks));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FUSE_TICKS, DEFAULT_FUSE_TICKS);
        builder.define(FLIGHT_TICKS, 0);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < RENDER_DISTANCE_SQR;
    }

    @Override
    public void tick() {
        super.tick();

        int fuse = getFuseTicks();
        if (fuse > 0) {
            if (level().isClientSide) {
                spawnFuseSparks();
            } else if (level() instanceof ServerLevel server) {
                int nextFuse = fuse - 1;
                setFuseTicks(nextFuse);
                if (nextFuse == 0) {
                    launch(server);
                }
            }
            return;
        }

        if (level().isClientSide) {
            spawnFlightTrail();
        }

        Vec3 velocity = getDeltaMovement();
        double nextY = Math.min(velocity.y + ACCELERATION_Y, MAX_SPEED_Y);
        setDeltaMovement(velocity.x, nextY, velocity.z);
        move(MoverType.SELF, getDeltaMovement());

        if (level() instanceof ServerLevel server) {
            int nextFlight = getFlightTicks() + 1;
            setFlightTicks(nextFlight);
            if (nextFlight >= MAX_FLIGHT_TICKS || (verticalCollision && !verticalCollisionBelow)) {
                explode(server);
            }
        }
    }

    private void launch(ServerLevel server) {
        double driftX = (random.nextDouble() - 0.5) * 2.0 * HORIZONTAL_DRIFT;
        double driftZ = (random.nextDouble() - 0.5) * 2.0 * HORIZONTAL_DRIFT;
        setDeltaMovement(driftX, LAUNCH_SPEED_Y, driftZ);
        hasImpulse = true;
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.AMBIENT, 3.0F, 1.0F);
    }

    private void explode(ServerLevel server) {
        Vec3 pos = position();
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                SoundSource.AMBIENT, 4.0F, 0.95F + random.nextFloat() * 0.1F);
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_TWINKLE,
                SoundSource.AMBIENT, 3.0F, 1.1F);

        server.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
        server.sendParticles(ParticleTypes.FIREWORK, pos.x, pos.y, pos.z, 40, 0.25, 0.25, 0.25, 0.35);
        server.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 18, 0.2, 0.2, 0.2, 0.12);

        FirecrackerExplosion.burst(server, pos, this, ownerUuid);
        discard();
    }

    private void spawnFuseSparks() {
        double topY = getY() + 0.65;
        level().addParticle(ParticleTypes.FLAME, getX(), topY, getZ(),
                (random.nextDouble() - 0.5) * 0.04, 0.05 + random.nextDouble() * 0.04,
                (random.nextDouble() - 0.5) * 0.04);
        if (tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.SMOKE, getX(), topY, getZ(),
                    (random.nextDouble() - 0.5) * 0.02, 0.04, (random.nextDouble() - 0.5) * 0.02);
        }
    }

    private void spawnFlightTrail() {
        for (int i = 0; i < 2; i++) {
            level().addParticle(ParticleTypes.FIREWORK, getX(), getY(), getZ(),
                    random.nextGaussian() * 0.05, -getDeltaMovement().y * 0.45, random.nextGaussian() * 0.05);
        }
        level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(),
                (random.nextDouble() - 0.5) * 0.04, -0.15, (random.nextDouble() - 0.5) * 0.04);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setFuseTicks(tag.getInt(FUSE_TICKS_TAG));
        setFlightTicks(tag.getInt(FLIGHT_TICKS_TAG));
        ownerUuid = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt(FUSE_TICKS_TAG, getFuseTicks());
        tag.putInt(FLIGHT_TICKS_TAG, getFlightTicks());
        if (ownerUuid != null) {
            tag.putUUID(OWNER_TAG, ownerUuid);
        }
    }
}
