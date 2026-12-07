package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FestivalFireworkEntity extends FireworkCarrierEntity {
    public static final int DEFAULT_FUSE_TICKS = 16;
    public static final int MAX_FLIGHT_TICKS = 36;
    private static final double LAUNCH_SPEED_Y = 0.72;
    private static final double ACCELERATION_Y = 0.035;
    private static final double MAX_SPEED_Y = 1.25;
    private static final double HORIZONTAL_DRIFT = 0.015;
    private static final double RENDER_DISTANCE_SQR = 16384.0;
    private static final String IGNITED_TAG = "Ignited";
    private static final String FUSE_TICKS_TAG = "FuseTicks";
    private static final String FLIGHT_TICKS_TAG = "FlightTicks";
    private static final String OWNER_TAG = "Owner";

    private static final EntityDataAccessor<Boolean> IGNITED = SynchedEntityData.defineId(
            FestivalFireworkEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FUSE_TICKS = SynchedEntityData.defineId(
            FestivalFireworkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIGHT_TICKS = SynchedEntityData.defineId(
            FestivalFireworkEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;

    public FestivalFireworkEntity(EntityType<? extends FestivalFireworkEntity> type, Level level) {
        super(type, level);
    }

    public boolean isIgnited() {
        return entityData.get(IGNITED);
    }

    public void setIgnited(boolean ignited) {
        entityData.set(IGNITED, ignited);
    }

    public void ignite(@Nullable UUID owner) {
        this.ownerUuid = owner;
        setIgnited(true);
        setFuseTicks(DEFAULT_FUSE_TICKS);
        setFlightTicks(0);
        claimBasin();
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
        super.defineSynchedData(builder);
        builder.define(IGNITED, true);
        builder.define(FUSE_TICKS, DEFAULT_FUSE_TICKS);
        builder.define(FLIGHT_TICKS, 0);
    }

    @Override
    protected boolean shouldSimulatePhysics() {
        return !isIgnited();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isIgnited() && super.canBeCollidedWith();
    }

    @Override
    public boolean isPickable() {
        return !isIgnited() && super.isPickable();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < RENDER_DISTANCE_SQR;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isIgnited()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (FuseIgnitionUtil.isIgniter(stack)) {
            if (level() instanceof ServerLevel server) {
                ignite(player.getUUID());
                FuseIgnitionUtil.consumeIgniter(player, hand, stack);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
                        SoundSource.BLOCKS, 0.9F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (stack.isEmpty()) {
            if (level() instanceof ServerLevel server) {
                collectToPlayer(server, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || isIgnited()) {
            return false;
        }
        if (level() instanceof ServerLevel server) {
            Player attacker = source.getEntity() instanceof Player player ? player : null;
            collectToPlayer(server, attacker);
        }
        return true;
    }

    private void collectToPlayer(ServerLevel server, @Nullable Player player) {
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.BAMBOO_BREAK,
                SoundSource.BLOCKS, 0.7F, 1.0F);
        if (player == null || !player.getAbilities().instabuild) {
            ItemStack stack = new ItemStack(ModItems.FESTIVAL_FIREWORK.get());
            if (player == null || !player.getInventory().add(stack)) {
                spawnAtLocation(stack);
            }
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
        double driftX = (random.nextDouble() - 0.5) * 2.0 * HORIZONTAL_DRIFT;
        double driftZ = (random.nextDouble() - 0.5) * 2.0 * HORIZONTAL_DRIFT;
        setDeltaMovement(driftX, LAUNCH_SPEED_Y, driftZ);
        this.hasImpulse = true;
        this.hurtMarked = true;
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
        super.readAdditionalSaveData(tag);
        setIgnited(!tag.contains(IGNITED_TAG) || tag.getBoolean(IGNITED_TAG));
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
