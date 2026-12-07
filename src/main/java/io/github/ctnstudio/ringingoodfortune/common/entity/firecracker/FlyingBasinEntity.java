package io.github.ctnstudio.ringingoodfortune.common.entity.firecracker;

import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FlyingBasinEntity extends Entity {
    private static final double GRAVITY = 0.05;
    private static final double AIR_DRAG = 0.98;
    private static final double BOUNCE_DAMPING = 0.35;
    private static final double GROUND_FRICTION = 0.6;
    private static final double SETTLE_SPEED_Y = 0.14;
    private static final double SETTLE_SPEED_HORIZ_SQR = 0.0025;
    private static final double BLAST_DIRECT_HEAD_RANGE = 2.2;
    private static final float BLAST_DIRECT_HEAD_CHANCE = 0.30F;
    private static final double FALL_HEAD_INFLATE = 0.35;
    private static final float FALL_HEAD_CHANCE = 0.45F;
    private static final float LAUNCH_SPIN_SPEED = 24.0F;
    private static final String IS_BUCKET_TAG = "IsBucket";
    private static final String INVERTED_TAG = "Inverted";
    private static final String SPIN_SPEED_TAG = "SpinSpeed";
    private static final String LAUNCHED_TAG = "Launched";
    private static final String LAST_LAUNCHER_TAG = "LastLauncher";

    private static final EntityDataAccessor<Boolean> IS_BUCKET = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> INVERTED = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SPIN_SPEED = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.FLOAT);

    @Nullable
    private UUID lastLauncher;
    private boolean launched;
    private float spinAngle;
    private float prevSpinAngle;
    private final Set<UUID> triedHeadTargets = new HashSet<>();

    public FlyingBasinEntity(EntityType<? extends FlyingBasinEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public boolean isBucket() {
        return entityData.get(IS_BUCKET);
    }

    public void setBucket(boolean bucket) {
        entityData.set(IS_BUCKET, bucket);
    }

    public boolean isInverted() {
        return entityData.get(INVERTED);
    }

    public void setInverted(boolean inverted) {
        entityData.set(INVERTED, inverted);
    }

    public float getSpinSpeed() {
        return entityData.get(SPIN_SPEED);
    }

    public void setSpinSpeed(float spinSpeed) {
        entityData.set(SPIN_SPEED, spinSpeed);
    }

    public boolean isLaunched() {
        return launched;
    }

    public float getSpinAngle(float partialTick) {
        return Mth.lerp(partialTick, prevSpinAngle, spinAngle);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IS_BUCKET, false);
        builder.define(INVERTED, true);
        builder.define(SPIN_SPEED, 0.0F);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    public void launchFromBlast(Vec3 blastPos, @Nullable ServerPlayer launcher) {
        Vec3 delta = position().subtract(blastPos);
        double horizDist = Math.hypot(delta.x, delta.z);
        double dirX = horizDist > 1.0E-4 ? delta.x / horizDist : 0.0;
        double dirZ = horizDist > 1.0E-4 ? delta.z / horizDist : 0.0;

        double vx = dirX * (0.18 + random.nextDouble() * 0.14) + (random.nextDouble() - 0.5) * 0.18;
        double vy = 0.85 + random.nextDouble() * 0.30;
        double vz = dirZ * (0.18 + random.nextDouble() * 0.14) + (random.nextDouble() - 0.5) * 0.18;

        setDeltaMovement(vx, vy, vz);
        setOnGround(false);
        hasImpulse = true;
        launched = true;
        triedHeadTargets.clear();
        setInverted(true);
        setSpinSpeed(LAUNCH_SPIN_SPEED);
        lastLauncher = launcher != null ? launcher.getUUID() : null;

        if (level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND,
                    SoundSource.BLOCKS, 0.85F, 1.35F);

            double maxRangeSqr = BLAST_DIRECT_HEAD_RANGE * BLAST_DIRECT_HEAD_RANGE;
            List<ServerPlayer> nearby = server.getEntitiesOfClass(ServerPlayer.class,
                    new AABB(blastPos, blastPos).inflate(BLAST_DIRECT_HEAD_RANGE),
                    player -> player.isAlive() && !player.isSpectator()
                            && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                            && player.position().distanceToSqr(blastPos) <= maxRangeSqr);
            for (ServerPlayer target : nearby) {
                if (random.nextFloat() < BLAST_DIRECT_HEAD_CHANCE) {
                    equipOntoHead(server, target);
                    return;
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        prevSpinAngle = spinAngle;
        spinAngle += getSpinSpeed();

        Vec3 prevVel = getDeltaMovement();
        double vx = prevVel.x * AIR_DRAG;
        double vy = prevVel.y - GRAVITY;
        double vz = prevVel.z * AIR_DRAG;

        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());

        if (onGround()) {
            if (Math.abs(prevVel.y) > SETTLE_SPEED_Y) {
                setDeltaMovement(vx * GROUND_FRICTION, -prevVel.y * BOUNCE_DAMPING, vz * GROUND_FRICTION);
                setOnGround(false);
                setSpinSpeed(getSpinSpeed() * 0.55F);
                if (level() instanceof ServerLevel server) {
                    server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND,
                            SoundSource.BLOCKS, 0.45F, 1.45F);
                }
            } else {
                double settledVx = vx * GROUND_FRICTION;
                double settledVz = vz * GROUND_FRICTION;
                if (settledVx * settledVx + settledVz * settledVz < SETTLE_SPEED_HORIZ_SQR) {
                    setDeltaMovement(Vec3.ZERO);
                    launched = false;
                    setSpinSpeed(0.0F);
                } else {
                    setDeltaMovement(settledVx, 0.0, settledVz);
                    setSpinSpeed(getSpinSpeed() * 0.5F);
                }
            }
        } else if (level() instanceof ServerLevel server && launched) {
            List<ServerPlayer> candidates = server.getEntitiesOfClass(ServerPlayer.class,
                    getBoundingBox().inflate(FALL_HEAD_INFLATE),
                    player -> player.isAlive() && !player.isSpectator()
                            && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
            for (ServerPlayer target : candidates) {
                if (triedHeadTargets.add(target.getUUID()) && random.nextFloat() < FALL_HEAD_CHANCE) {
                    equipOntoHead(server, target);
                    return;
                }
            }
        }
    }

    private void equipOntoHead(ServerLevel server, ServerPlayer target) {
        ItemStack helmet = isBucket() ? new ItemStack(Items.BUCKET) : new ItemStack(ModItems.IRON_BASIN.get());
        target.setItemSlot(EquipmentSlot.HEAD, helmet);
        server.playSound(null, target.getX(), target.getY() + target.getEyeHeight(), target.getZ(),
                SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7F, 1.6F);

        ModCriteriaTriggers.BASIN_HEAD.get().trigger(target);
        if (lastLauncher != null && !lastLauncher.equals(target.getUUID())) {
            Entity launcherEntity = server.getEntity(lastLauncher);
            if (launcherEntity instanceof ServerPlayer launcherPlayer) {
                ModCriteriaTriggers.BASIN_HEAD.get().trigger(launcherPlayer);
            }
        }

        discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level() instanceof ServerLevel server) {
            collectToPlayer(server, player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        if (level() instanceof ServerLevel server) {
            Player attacker = source.getEntity() instanceof Player player ? player : null;
            collectToPlayer(server, attacker);
        }
        return true;
    }

    private void collectToPlayer(ServerLevel server, @Nullable Player player) {
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.LANTERN_BREAK,
                SoundSource.BLOCKS, 0.7F, 1.1F);
        if (player == null || !player.getAbilities().instabuild) {
            ItemStack stack = isBucket() ? new ItemStack(Items.BUCKET) : new ItemStack(ModItems.IRON_BASIN.get());
            if (player == null || !player.getInventory().add(stack)) {
                spawnAtLocation(stack);
            }
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setBucket(tag.getBoolean(IS_BUCKET_TAG));
        setInverted(tag.getBoolean(INVERTED_TAG));
        setSpinSpeed(tag.getFloat(SPIN_SPEED_TAG));
        launched = tag.getBoolean(LAUNCHED_TAG);
        lastLauncher = tag.hasUUID(LAST_LAUNCHER_TAG) ? tag.getUUID(LAST_LAUNCHER_TAG) : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean(IS_BUCKET_TAG, isBucket());
        tag.putBoolean(INVERTED_TAG, isInverted());
        tag.putFloat(SPIN_SPEED_TAG, getSpinSpeed());
        tag.putBoolean(LAUNCHED_TAG, launched);
        if (lastLauncher != null) {
            tag.putUUID(LAST_LAUNCHER_TAG, lastLauncher);
        }
    }
}
