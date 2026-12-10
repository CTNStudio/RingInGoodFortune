package io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker;

import io.github.ctnstudio.ringingoodfortune.common.gameplay.firecracker.fuse.FuseState;
import io.github.ctnstudio.ringingoodfortune.events.SnapCrackerTickEvents;
import io.github.ctnstudio.ringingoodfortune.network.clientbound.FirecrackerBurstPayload;
import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerExplosion;
import io.github.ctnstudio.ringingoodfortune.util.collision.SnapCrackerHitSelection.SurfaceHit;
import io.github.ctnstudio.ringingoodfortune.util.firecracker.FuseIgnitionUtil;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public class ThrownSnapCracker extends ThrowableItemProjectile {
    private static final float BLAST_RADIUS = 2.5F;
    private static final double KNOCKBACK_STRENGTH = 0.28;
    private static final int TICKS_PER_ROLL = 10;
    private static final long UNSET_ROLL_START = Long.MIN_VALUE;
    private static final String ROLL_START_TAG = "RollStartGameTime";
    private static final long UNSET_CHAIN_DETONATE_TICK = Long.MIN_VALUE;
    private static final String CHAIN_DETONATE_TICK_TAG = "ChainDetonateTick";
    private static final EntityDataAccessor<Long> ROLL_START = SynchedEntityData.defineId(
            ThrownSnapCracker.class, EntityDataSerializers.LONG);
    private long chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;

    public ThrownSnapCracker(EntityType<? extends ThrownSnapCracker> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ROLL_START, UNSET_ROLL_START);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide() && entityData.get(ROLL_START) == UNSET_ROLL_START) {
            entityData.set(ROLL_START, level().getGameTime());
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        long start = entityData.get(ROLL_START);
        if (start != UNSET_ROLL_START) {
            tag.putLong(ROLL_START_TAG, start);
        }
        if (chainDetonateTick != UNSET_CHAIN_DETONATE_TICK) {
            tag.putLong(CHAIN_DETONATE_TICK_TAG, chainDetonateTick);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(ROLL_START_TAG, Tag.TAG_LONG)) {
            entityData.set(ROLL_START, tag.getLong(ROLL_START_TAG));
        }
        chainDetonateTick = tag.contains(CHAIN_DETONATE_TICK_TAG, Tag.TAG_LONG)
                ? tag.getLong(CHAIN_DETONATE_TICK_TAG) : UNSET_CHAIN_DETONATE_TICK;
    }

    public void armChainDetonation(ServerLevel server, @Nullable UUID owner) {
        if (getOwner() == null && owner != null) {
            setOwner(server.getEntity(owner));
        }
        long targetTick = FuseState.now(server) + FuseState.DEFAULT_BLAST_DURATION;
        if (chainDetonateTick == UNSET_CHAIN_DETONATE_TICK || targetTick < chainDetonateTick) {
            chainDetonateTick = targetTick;
        }
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel server && !isPassenger() && SnapCrackerTickEvents.defer(server, this)) {
            return;
        }
        if (!isRemoved() && level() instanceof ServerLevel server && chainDetonateTick != UNSET_CHAIN_DETONATE_TICK) {
            if (FuseState.now(server) >= chainDetonateTick) {
                chainDetonateTick = UNSET_CHAIN_DETONATE_TICK;
                Vec3 impact = position();
                detonate(server, impact, impact);
                discard();
            }
            return;
        }
        super.tick();
        if (!isRemoved() && level() instanceof ServerLevel server && FuseIgnitionUtil.isInLavaHazard(server, this)) {
            Vec3 impact = position();
            detonate(server, impact, impact);
            discard();
        }
    }

    @Override
    public ItemStack getPickedResult(HitResult target) {
        ItemStack stack = getItem();
        return stack.isEmpty() ? new ItemStack(ModItems.SNAP_CRACKER.get()) : stack.copyWithCount(1);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SNAP_CRACKER.get();
    }

    public Quaternionf getFlightRotation(float partialTick) {
        float yaw = -Mth.rotLerp(partialTick, yRotO, getYRot());
        float pitch = Mth.rotLerp(partialTick, xRotO, getXRot());
        float roll = rollDegrees(level().getGameTime(), entityData.get(ROLL_START), partialTick);
        return new Quaternionf().rotationYXZ(yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
    }

    private static float rollDegrees(long gameTime, long start, float partialTick) {
        if (start == UNSET_ROLL_START || gameTime <= start) {
            return 0.0F;
        }
        long previousPhase = (gameTime - start - 1) % TICKS_PER_ROLL;
        return (previousPhase + partialTick) * (360.0F / TICKS_PER_ROLL);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel server) || isRemoved()) {
            return;
        }

        Vec3 impact = hit.getLocation();
        detonate(server, impact, hit instanceof SurfaceHit surfaceHit ? surfaceHit.surfacePosition() : impact);
        discard();
    }

    private void detonate(ServerLevel server, Vec3 impact, Vec3 particlePosition) {
        Entity owner = getOwner();
        DamageSource damageSource = server.damageSources().explosion(this, owner);
        Explosion explosion = new Explosion(server, this, damageSource,
                null, impact.x, impact.y, impact.z, 1.2F, false, Explosion.BlockInteraction.KEEP,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION, SoundEvents.GENERIC_EXPLODE);

        if (EventHooks.onExplosionStart(server, explosion)) {
            return;
        }

        server.gameEvent(this, GameEvent.EXPLODE, impact);
        server.playSound(null, impact.x, impact.y, impact.z,
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.NEUTRAL, 0.85F, 2.1F);

        List<Entity> affected = server.getEntities(this, new AABB(impact, impact).inflate(BLAST_RADIUS),
                entity -> entity instanceof LivingEntity && entity.isAlive() && !entity.isSpectator()
                        && entity.distanceToSqr(impact) <= BLAST_RADIUS * BLAST_RADIUS);
        EventHooks.onExplosionDetonate(server, explosion, affected, BLAST_RADIUS);

        for (Entity entity : affected) {
            if (entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator()) {
                Vec3 push = living.position().subtract(impact);
                double distance = Math.max(push.length(), 0.25);
                double falloff = 1.0 - Math.min(distance / BLAST_RADIUS, 1.0);
                if (falloff > 0.0) {
                    float damage = (float) (FirecrackerExplosion.DAMAGE_LIGHT * falloff);
                    if (damage > 0.0F) {
                        living.hurt(damageSource, damage);
                    }
                    if (living.isAlive()) {
                        Vec3 impulse = push.normalize().scale(KNOCKBACK_STRENGTH * falloff);
                        living.push(impulse.x, Math.max(impulse.y, 0.08 * falloff), impulse.z);
                        living.hurtMarked = true;
                    }
                }
            }
        }

        PacketDistributor.sendToPlayersTrackingChunk(server, new ChunkPos(BlockPos.containing(particlePosition)),
                new FirecrackerBurstPayload(particlePosition, FirecrackerBurstPayload.Style.SNAP));
        if (owner instanceof ServerPlayer serverPlayer) {
            ModCriteriaTriggers.SNAP_POP.get().trigger(serverPlayer);
        }
    }
}
