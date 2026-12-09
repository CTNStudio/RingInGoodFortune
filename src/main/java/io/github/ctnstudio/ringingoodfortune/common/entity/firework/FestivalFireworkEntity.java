package io.github.ctnstudio.ringingoodfortune.common.entity.firework;

import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.registry.ModBlocks;
import io.github.ctnstudio.ringingoodfortune.util.entity.PropInteractionUtil;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FireworkFlightUtil;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FestivalFireworkEntity extends FireworkCarrierEntity implements GeoEntity {
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
    public static final int DEFAULT_FUSE_TICKS = 16;
    public static final int MAX_FLIGHT_TICKS = 36;
    private static final double LAUNCH_SPEED = 0.72;
    private static final double ACCELERATION = 0.035;
    private static final double MAX_SPEED = 1.25;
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

    @Override
    protected void clearBurningFuse() {
        setIgnited(false);
        setFuseTicks(0);
        ownerUuid = null;
    }

    public void ignite(@Nullable UUID owner) {
        freezePhysicsRotation();
        this.ownerUuid = owner;
        setIgnited(true);
        resetFuseExposure();
        setFuseTicks(DEFAULT_FUSE_TICKS);
        setFlightTicks(0);
        claimBasin();
    }

    public void igniteForChainDetonation(ServerLevel server, @Nullable UUID owner) {
        if (isRemoved()) {
            return;
        }
        if (!isIgnited()) {
            ignite(owner);
        } else {
            if (owner != null && ownerUuid == null) {
                ownerUuid = owner;
            }
            if (getFuseTicks() == 1) {
                setFuseTicks(2);
            }
        }
        armChainDetonation(server);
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
        return !isIgnited() || getFuseTicks() > 0;
    }

    @Override
    public boolean participatesInObbContact() {
        return shouldSimulatePhysics() && super.participatesInObbContact();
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
    public ItemStack getPickedResult(HitResult target) {
        return recoverCoating(new ItemStack(ModItems.FESTIVAL_FIREWORK.get()));
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isIgnited()) {
            return InteractionResult.PASS;
        }
        InteractionResult waxing = tryInteractWaxing(player, hand);
        if (waxing.consumesAction()) {
            return waxing;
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
        if (PropInteractionUtil.hasPendingOffhandIgnition(player, hand)) {
            return InteractionResult.PASS;
        }
        return PropInteractionUtil.recover(this, player, hand, recoverCoating(new ItemStack(ModItems.FESTIVAL_FIREWORK.get())),
                SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof Player player)) {
            return super.skipAttackInteraction(attacker);
        }
        if (!isIgnited() && !isAirborne()) {
            PropInteractionUtil.breakByPlayer(this, player, recoverCoating(new ItemStack(ModItems.FESTIVAL_FIREWORK.get())),
                    ModBlocks.FESTIVAL_FIREWORK.get().defaultBlockState(), SoundEvents.BAMBOO_BREAK, 0.7F, 1.0F);
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved()) {
            return;
        }
        if (level() instanceof ServerLevel server) {
            if (FuseIgnitionUtil.isInLavaHazard(server, this)) {
                explode(server);
                return;
            }
            if (isChainDetonationDue(server)) {
                clearChainDetonation();
                detonateNow(server, ownerUuid);
                return;
            }
            if (isChainDetonationScheduled()) {
                return;
            }
            if (!isIgnited() && FuseIgnitionUtil.isTouchingFireHazard(server, this)) {
                ignite(ownerUuid);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
                        SoundSource.BLOCKS, 0.9F, 1.2F);
            }
        }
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
            return;
        }

        if (level() instanceof ServerLevel server) {
            setDeltaMovement(FireworkFlightUtil.accelerate(flightDirection(), getDeltaMovement(), ACCELERATION, MAX_SPEED));
            boolean caughtBasin = moveInFlight(server, getDeltaMovement());
            int nextFlight = getFlightTicks() + 1;
            setFlightTicks(nextFlight);
            int maxFlight = MAX_FLIGHT_TICKS + flightDurationBonusTicks(10);
            if (nextFlight >= maxFlight || ((horizontalCollision || verticalCollision) && !caughtBasin)) {
                explode(server);
            }
        }
    }

    private void launch(ServerLevel server) {
        detachGlue();
        setDeltaMovement(flightDirection().scale(LAUNCH_SPEED));
        this.hasImpulse = true;
        this.hurtMarked = true;
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.AMBIENT, 3.0F, 1.0F);
    }

    public void detonateNow(ServerLevel server, @Nullable UUID owner) {
        if (owner != null) {
            this.ownerUuid = owner;
        }
        explode(server);
    }

    private void explode(ServerLevel server) {
        Vec3 pos = position();
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                SoundSource.AMBIENT, 4.0F, 0.95F + random.nextFloat() * 0.1F);
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_TWINKLE,
                SoundSource.AMBIENT, 3.0F, 1.1F);

        sendBurstVisual(server, pos, false);

        FirecrackerExplosion.burst(server, pos, this, ownerUuid, FirecrackerExplosion.DAMAGE_HEAVY);
        discard();
    }

    private void spawnFuseSparks() {
        Vec3 mouth = barrelPoint(0.65);
        Vec3 axis = flightDirection();
        addLocalParticle(ParticleTypes.FLAME, mouth, axis.scale(0.05 + random.nextDouble() * 0.04));
        if (tickCount % 2 == 0) {
            addLocalParticle(ParticleTypes.SMOKE, mouth, axis.scale(0.04));
        }
    }

    private void spawnFlightTrail() {
        Vec3 bottom = barrelPoint(-0.04);
        Vec3 axis = flightDirection();
        Vec3 exhaust = FireworkFlightUtil.exhaust(axis, 0.32);
        for (int i = 0; i < 2; i++) {
            addLocalParticle(ParticleTypes.FIREWORK, bottom, exhaust.add(exhaustSpread(0.025)));
        }
        addLocalParticle(ParticleTypes.FLAME, bottom, FireworkFlightUtil.exhaust(axis, 0.15));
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

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animatableCache;
    }
}
