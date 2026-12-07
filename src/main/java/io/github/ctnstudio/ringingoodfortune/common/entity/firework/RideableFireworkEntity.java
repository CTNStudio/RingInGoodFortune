package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RideableFireworkEntity extends FireworkCarrierEntity {
    public static final int DEFAULT_FUSE_TICKS = 20;
    public static final int MAX_FLIGHT_TICKS = 45;
    private static final double PASSENGER_OFFSET_Y = 0.95;
    private static final double LAUNCH_SPEED_Y = 0.85;
    private static final double ACCELERATION_Y = 0.03;
    private static final double MAX_SPEED_Y = 1.45;
    private static final double RENDER_DISTANCE_SQR = 16384.0;
    private static final String IGNITED_TAG = "Ignited";
    private static final String FUSE_TICKS_TAG = "FuseTicks";
    private static final String FLIGHT_TICKS_TAG = "FlightTicks";
    private static final String OWNER_TAG = "Owner";

    private static final EntityDataAccessor<Boolean> IGNITED = SynchedEntityData.defineId(
            RideableFireworkEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FUSE_TICKS = SynchedEntityData.defineId(
            RideableFireworkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIGHT_TICKS = SynchedEntityData.defineId(
            RideableFireworkEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;

    public RideableFireworkEntity(EntityType<? extends RideableFireworkEntity> type, Level level) {
        super(type, level);
    }

    public boolean isIgnited() {
        return entityData.get(IGNITED);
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

    public void ignite(@Nullable UUID owner) {
        this.ownerUuid = owner;
        entityData.set(IGNITED, true);
        setFuseTicks(DEFAULT_FUSE_TICKS);
        setFlightTicks(0);
        claimBasin();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IGNITED, false);
        builder.define(FUSE_TICKS, 0);
        builder.define(FLIGHT_TICKS, 0);
    }

    @Override
    protected boolean shouldSimulatePhysics() {
        return !isIgnited();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (passenger instanceof FlyingBasinEntity) {
            return super.canAddPassenger(passenger);
        }
        return getPassengers().stream().noneMatch(rider -> !(rider instanceof FlyingBasinEntity));
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0.0, PASSENGER_OFFSET_Y, 0.0);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isIgnited();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < RENDER_DISTANCE_SQR;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (FuseIgnitionUtil.isIgniter(stack)) {
            if (isIgnited()) {
                return InteractionResult.PASS;
            }
            if (level() instanceof ServerLevel server) {
                ignite(player.getUUID());
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (!isIgnited() && getPassengers().isEmpty() && player.isSecondaryUseActive() && stack.isEmpty()) {
            if (level() instanceof ServerLevel server) {
                dropAsItem(server, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (!isIgnited() && !player.isPassengerOfSameVehicle(this) && canAddPassenger(player)) {
            if (!level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || isIgnited() || !getPassengers().isEmpty()) {
            return false;
        }

        if (level() instanceof ServerLevel server) {
            Player attacker = source.getEntity() instanceof Player player ? player : null;
            dropAsItem(server, attacker);
        }
        return true;
    }

    private void dropAsItem(ServerLevel server, @Nullable Player player) {
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.BAMBOO_BREAK,
                SoundSource.BLOCKS, 0.8F, 0.9F);
        if (player == null || !player.getAbilities().instabuild) {
            spawnAtLocation(ModBlocks.BIG_FIREWORK.get());
        }
        discard();
    }

    @Override
    public void tick() {
        super.tick();

        if (!isIgnited()) {
            return;
        }

        int fuse = getFuseTicks();
        if (fuse > 0) {
            if (level().isClientSide) {
                spawnCountdownSparks();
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
            spawnFlightExhaust();
        }

        Vec3 velocity = getDeltaMovement();
        double nextY = Math.min(velocity.y + ACCELERATION_Y, MAX_SPEED_Y);
        setDeltaMovement(0.0, nextY, 0.0);
        if (level() instanceof ServerLevel server) {
            boolean caughtBasin = moveInFlight(server, getDeltaMovement());
            int nextFlight = getFlightTicks() + 1;
            setFlightTicks(nextFlight);
            if (nextFlight >= MAX_FLIGHT_TICKS || (verticalCollision && !verticalCollisionBelow && !caughtBasin)) {
                explode(server);
            }
        } else {
            move(MoverType.SELF, getDeltaMovement());
        }
    }

    private void launch(ServerLevel server) {
        setDeltaMovement(0.0, LAUNCH_SPEED_Y, 0.0);
        this.hasImpulse = true;
        this.hurtMarked = true;
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.AMBIENT, 3.5F, 0.85F);
    }

    private void explode(ServerLevel server) {
        Vec3 pos = position();
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                SoundSource.AMBIENT, 5.0F, 0.9F);
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_TWINKLE,
                SoundSource.AMBIENT, 4.0F, 1.0F);

        server.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 0.5, pos.z, 2, 0.2, 0.2, 0.2, 0.0);
        server.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 0.5, pos.z, 4, 0.6, 0.6, 0.6, 0.05);
        server.sendParticles(ParticleTypes.FIREWORK, pos.x, pos.y + 0.5, pos.z, 80, 0.5, 0.5, 0.5, 0.55);
        server.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.5, pos.z, 32, 0.4, 0.4, 0.4, 0.2);

        FirecrackerExplosion.burst(server, pos, this, ownerUuid);
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof ServerPlayer serverPlayer) {
                ModCriteriaTriggers.SKY_RIDER.get().trigger(serverPlayer);
            }
        }
        ejectPassengers();
        discard();
    }

    private void spawnCountdownSparks() {
        for (int i = 0; i < 3; i++) {
            double offsetX = (random.nextDouble() - 0.5) * 0.4;
            double offsetZ = (random.nextDouble() - 0.5) * 0.4;
            level().addParticle(ParticleTypes.FLAME, getX() + offsetX, getY() + 0.1, getZ() + offsetZ,
                    offsetX * 0.18, 0.05 + random.nextDouble() * 0.06, offsetZ * 0.18);
        }
        level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.15, getZ(),
                (random.nextDouble() - 0.5) * 0.06, 0.05, (random.nextDouble() - 0.5) * 0.06);
        if (tickCount % 2 == 0) {
            level().addParticle(ParticleTypes.FIREWORK, getX(), getY() + 0.95, getZ(),
                    (random.nextDouble() - 0.5) * 0.1, 0.12, (random.nextDouble() - 0.5) * 0.1);
        }
    }

    private void spawnFlightExhaust() {
        for (int i = 0; i < 4; i++) {
            level().addParticle(ParticleTypes.FIREWORK, getX(), getY(), getZ(),
                    random.nextGaussian() * 0.08, -getDeltaMovement().y * 0.5, random.nextGaussian() * 0.08);
        }
        for (int i = 0; i < 2; i++) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(),
                    (random.nextDouble() - 0.5) * 0.1, -0.25, (random.nextDouble() - 0.5) * 0.1);
        }
        level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY() - 0.1, getZ(),
                (random.nextDouble() - 0.5) * 0.05, -0.15, (random.nextDouble() - 0.5) * 0.05);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(IGNITED, tag.getBoolean(IGNITED_TAG));
        setFuseTicks(tag.getInt(FUSE_TICKS_TAG));
        setFlightTicks(tag.getInt(FLIGHT_TICKS_TAG));
        ownerUuid = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(IGNITED_TAG, isIgnited());
        tag.putInt(FUSE_TICKS_TAG, getFuseTicks());
        tag.putInt(FLIGHT_TICKS_TAG, getFlightTicks());
        if (ownerUuid != null) {
            tag.putUUID(OWNER_TAG, ownerUuid);
        }
    }
}
