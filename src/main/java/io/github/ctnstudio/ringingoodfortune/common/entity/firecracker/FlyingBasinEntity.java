package io.github.ctnstudio.ringingoodfortune.common.entity.firecracker;

import io.github.ctnstudio.ringingoodfortune.registry.ModCriteriaTriggers;
import io.github.ctnstudio.ringingoodfortune.registry.ModItems;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FlyingBasinEntity extends Entity {
    private static final double GRAVITY = 0.05;
    private static final double AIR_DRAG = 0.985;
    private static final double BOUNCE_DAMPING = 0.42;
    private static final double WALL_BOUNCE_DAMPING = 0.45;
    private static final double GROUND_FRICTION = 0.62;
    private static final double SETTLE_SPEED_Y = 0.14;
    private static final double SETTLE_SPEED_HORIZ_SQR = 0.0025;
    private static final double BLAST_DIRECT_HEAD_RANGE = 2.2;
    private static final float BLAST_DIRECT_HEAD_CHANCE = 0.30F;
    private static final double FALL_HEAD_INFLATE = 0.35;
    private static final float FALL_HEAD_CHANCE = 0.45F;
    private static final double IMPACT_SPEED_SQR_THRESHOLD = 0.08;
    private static final long IMPACT_HIT_COOLDOWN_TICKS = 10L;
    private static final long LAUNCHER_GRACE_TICKS = 6L;
    private static final String IS_BUCKET_TAG = "IsBucket";
    private static final String INVERTED_TAG = "Inverted";
    private static final String ANG_VEL_X_TAG = "AngVelX";
    private static final String ANG_VEL_Y_TAG = "AngVelY";
    private static final String ANG_VEL_Z_TAG = "AngVelZ";
    private static final String LAUNCHED_TAG = "Launched";
    private static final String LAST_LAUNCHER_TAG = "LastLauncher";

    private static final EntityDataAccessor<Boolean> IS_BUCKET = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> INVERTED = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LAUNCHED = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> ANG_VEL_X = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANG_VEL_Y = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANG_VEL_Z = SynchedEntityData.defineId(
            FlyingBasinEntity.class, EntityDataSerializers.FLOAT);

    @Nullable
    private UUID lastLauncher;
    private long lastLaunchTick = -10L;
    private float rotX;
    private float rotY;
    private float rotZ;
    private float prevRotX;
    private float prevRotY;
    private float prevRotZ;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private final Set<UUID> triedHeadTargets = new HashSet<>();
    private final Map<UUID, Long> recentImpactHits = new HashMap<>();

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

    public float getAngVelX() {
        return entityData.get(ANG_VEL_X);
    }

    public float getAngVelY() {
        return entityData.get(ANG_VEL_Y);
    }

    public float getAngVelZ() {
        return entityData.get(ANG_VEL_Z);
    }

    public void setAngularVelocity(float velX, float velY, float velZ) {
        entityData.set(ANG_VEL_X, velX);
        entityData.set(ANG_VEL_Y, velY);
        entityData.set(ANG_VEL_Z, velZ);
    }

    public boolean isLaunched() {
        return entityData.get(LAUNCHED);
    }

    public void setLaunched(boolean launched) {
        entityData.set(LAUNCHED, launched);
    }

    public float getRotX(float partialTick) {
        return Mth.lerp(partialTick, prevRotX, rotX);
    }

    public float getRotY(float partialTick) {
        return Mth.lerp(partialTick, prevRotY, rotY);
    }

    public float getRotZ(float partialTick) {
        return Mth.lerp(partialTick, prevRotZ, rotZ);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IS_BUCKET, false);
        builder.define(INVERTED, true);
        builder.define(LAUNCHED, false);
        builder.define(ANG_VEL_X, 0.0F);
        builder.define(ANG_VEL_Y, 0.0F);
        builder.define(ANG_VEL_Z, 0.0F);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isRemoved();
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return (other.canBeCollidedWith() || other.isPushable()) && !isPassengerOfSameVehicle(other);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.IS_EXPLOSION) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpSteps = Math.max(steps, 3);
    }

    public void launchFromBlast(Vec3 blastPos, @Nullable ServerPlayer launcher) {
        launchFromBlast(blastPos, launcher, 1.5F);
    }

    public void launchFromBlast(Vec3 blastPos, @Nullable ServerPlayer launcher, float power) {
        long gameTime = level().getGameTime();
        if (gameTime - lastLaunchTick <= 1L) {
            return;
        }
        lastLaunchTick = gameTime;

        Vec3 delta = position().subtract(blastPos);
        double horizDist = Math.hypot(delta.x, delta.z);
        double dirX = horizDist > 1.0E-4 ? delta.x / horizDist : 0.0;
        double dirZ = horizDist > 1.0E-4 ? delta.z / horizDist : 0.0;

        double powerScale = Mth.clamp(power / 2.0, 0.75, 2.2);
        double horizSpeed = (0.16 + random.nextDouble() * 0.14) * powerScale;
        double vx = dirX * horizSpeed + (random.nextDouble() - 0.5) * 0.18 * powerScale;
        double vy = (0.78 + random.nextDouble() * 0.28) * powerScale;
        double vz = dirZ * horizSpeed + (random.nextDouble() - 0.5) * 0.18 * powerScale;
        Vec3 launchVel = new Vec3(vx, vy, vz);

        setDeltaMovement(launchVel);
        setOnGround(false);
        this.hasImpulse = true;
        this.hurtMarked = true;
        setLaunched(true);
        triedHeadTargets.clear();
        recentImpactHits.clear();
        setInverted(true);

        float angX = (float) ((dirZ * 18.0 + (random.nextDouble() - 0.5) * 26.0) * powerScale);
        float angY = (float) (((random.nextDouble() - 0.5) * 32.0) * powerScale);
        float angZ = (float) ((-dirX * 18.0 + (random.nextDouble() - 0.5) * 26.0) * powerScale);
        setAngularVelocity(angX, angY, angZ);
        lastLauncher = launcher != null ? launcher.getUUID() : null;

        if (level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND,
                    SoundSource.BLOCKS, 0.9F, 1.3F);

            launchRidersOnTop(server, launchVel);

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

    private void launchRidersOnTop(ServerLevel server, Vec3 launchVel) {
        AABB riderBox = getBoundingBox().inflate(0.2, 0.0, 0.2).expandTowards(0.0, 0.65, 0.0);
        List<Entity> riders = server.getEntities(this, riderBox,
                entity -> entity.isAlive() && !entity.isSpectator());
        double riderY = Math.max(launchVel.y, 0.85);
        for (Entity rider : riders) {
            rider.setDeltaMovement(launchVel.x * 0.85, riderY, launchVel.z * 0.85);
            rider.setOnGround(false);
            rider.hurtMarked = true;
        }
    }

    @Override
    public void tick() {
        super.tick();

        prevRotX = rotX;
        prevRotY = rotY;
        prevRotZ = rotZ;

        float angX = getAngVelX();
        float angY = getAngVelY();
        float angZ = getAngVelZ();

        if (level().isClientSide) {
            if (lerpSteps > 0) {
                double nextX = getX() + (lerpX - getX()) / lerpSteps;
                double nextY = getY() + (lerpY - getY()) / lerpSteps;
                double nextZ = getZ() + (lerpZ - getZ()) / lerpSteps;
                lerpSteps--;
                setPos(nextX, nextY, nextZ);
            }
            rotX += angX;
            rotY += angY;
            rotZ += angZ;
            if (!isLaunched() && Math.abs(angX) < 0.05F && Math.abs(angZ) < 0.05F) {
                relaxTiltToFlat();
            }
            return;
        }

        if (!isLaunched() && onGround() && getDeltaMovement().lengthSqr() < 1.0E-4 && hasSupportBelow()) {
            setDeltaMovement(Vec3.ZERO);
            relaxTiltToFlat();
            return;
        }

        rotX += angX;
        rotY += angY;
        rotZ += angZ;

        Vec3 prevVel = getDeltaMovement();
        double vx = prevVel.x * AIR_DRAG;
        double vy = prevVel.y - GRAVITY;
        double vz = prevVel.z * AIR_DRAG;

        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());

        boolean bounced = false;
        Vec3 postMove = getDeltaMovement();
        double nextVx = postMove.x;
        double nextVy = postMove.y;
        double nextVz = postMove.z;

        if (horizontalCollision) {
            if (Math.abs(vx) > 0.05 && Math.abs(postMove.x) < 1.0E-4) {
                nextVx = -vx * WALL_BOUNCE_DAMPING;
                bounced = true;
            }
            if (Math.abs(vz) > 0.05 && Math.abs(postMove.z) < 1.0E-4) {
                nextVz = -vz * WALL_BOUNCE_DAMPING;
                bounced = true;
            }
            if (bounced) {
                setAngularVelocity(angX * 0.72F, angY * 0.72F, angZ * 0.72F);
                playBounceClang(0.45F, 1.45F);
            }
        }

        if (verticalCollision && !onGround() && vy > 0.05) {
            nextVy = -vy * WALL_BOUNCE_DAMPING;
            setAngularVelocity(angX * 0.72F, angY * 0.72F, angZ * 0.72F);
            playBounceClang(0.45F, 1.45F);
            bounced = true;
        }

        if (onGround()) {
            if (Math.abs(prevVel.y) > SETTLE_SPEED_Y) {
                setDeltaMovement(nextVx * GROUND_FRICTION, -prevVel.y * BOUNCE_DAMPING, nextVz * GROUND_FRICTION);
                setOnGround(false);
                setAngularVelocity(angX * 0.55F, angY * 0.55F, angZ * 0.55F);
                playBounceClang(0.45F, 1.45F);
            } else {
                double settledVx = nextVx * GROUND_FRICTION;
                double settledVz = nextVz * GROUND_FRICTION;
                if (settledVx * settledVx + settledVz * settledVz < SETTLE_SPEED_HORIZ_SQR) {
                    setDeltaMovement(Vec3.ZERO);
                    setLaunched(false);
                    setAngularVelocity(0.0F, 0.0F, 0.0F);
                    relaxTiltToFlat();
                } else {
                    setDeltaMovement(settledVx, 0.0, settledVz);
                    setAngularVelocity(angX * 0.5F, angY * 0.5F, angZ * 0.5F);
                }
            }
        } else {
            if (bounced) {
                setDeltaMovement(nextVx, nextVy, nextVz);
            }
            if (level() instanceof ServerLevel server && isLaunched()) {
                handleFlyingImpacts(server);
            }
        }
    }

    private boolean hasSupportBelow() {
        AABB probe = getBoundingBox().move(0.0, -0.05, 0.0);
        return !level().noCollision(this, probe);
    }

    private void relaxTiltToFlat() {
        rotX = dampAngleToZero(rotX);
        rotZ = dampAngleToZero(rotZ);
    }

    private static float dampAngleToZero(float angle) {
        float wrapped = Mth.wrapDegrees(angle);
        if (Math.abs(wrapped) < 0.5F) {
            return 0.0F;
        }
        return wrapped * 0.6F;
    }

    private void playBounceClang(float volume, float pitch) {
        if (level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND,
                    SoundSource.BLOCKS, volume, pitch);
        }
    }

    private void handleFlyingImpacts(ServerLevel server) {
        Vec3 vel = getDeltaMovement();
        double speedSqr = vel.lengthSqr();
        long now = server.getGameTime();

        List<ServerPlayer> headCandidates = server.getEntitiesOfClass(ServerPlayer.class,
                getBoundingBox().inflate(FALL_HEAD_INFLATE),
                player -> player.isAlive() && !player.isSpectator()
                        && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
        for (ServerPlayer target : headCandidates) {
            if (triedHeadTargets.add(target.getUUID()) && random.nextFloat() < FALL_HEAD_CHANCE) {
                equipOntoHead(server, target);
                return;
            }
        }

        if (speedSqr <= IMPACT_SPEED_SQR_THRESHOLD) {
            return;
        }

        double speed = Math.sqrt(speedSqr);
        float damage = Mth.lerp(Mth.clamp((float) ((speed - 0.28) / 0.92), 0.0F, 1.0F), 2.0F, 4.0F);
        List<LivingEntity> targets = server.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(0.15),
                entity -> entity.isAlive() && !entity.isSpectator());
        for (LivingEntity target : targets) {
            if (lastLauncher != null && lastLauncher.equals(target.getUUID())
                    && now - lastLaunchTick < LAUNCHER_GRACE_TICKS) {
                continue;
            }
            Long lastHit = recentImpactHits.get(target.getUUID());
            if (lastHit != null && now - lastHit < IMPACT_HIT_COOLDOWN_TICKS) {
                continue;
            }
            recentImpactHits.put(target.getUUID(), now);
            target.hurt(damageSources().flyIntoWall(), damage);
            target.push(vel.x * 0.35, 0.18, vel.z * 0.35);
            target.hurtMarked = true;
            playBounceClang(0.55F, 1.55F);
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
        setAngularVelocity(tag.getFloat(ANG_VEL_X_TAG), tag.getFloat(ANG_VEL_Y_TAG), tag.getFloat(ANG_VEL_Z_TAG));
        setLaunched(tag.getBoolean(LAUNCHED_TAG));
        lastLauncher = tag.hasUUID(LAST_LAUNCHER_TAG) ? tag.getUUID(LAST_LAUNCHER_TAG) : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean(IS_BUCKET_TAG, isBucket());
        tag.putBoolean(INVERTED_TAG, isInverted());
        tag.putFloat(ANG_VEL_X_TAG, getAngVelX());
        tag.putFloat(ANG_VEL_Y_TAG, getAngVelY());
        tag.putFloat(ANG_VEL_Z_TAG, getAngVelZ());
        tag.putBoolean(LAUNCHED_TAG, isLaunched());
        if (lastLauncher != null) {
            tag.putUUID(LAST_LAUNCHER_TAG, lastLauncher);
        }
    }
}
