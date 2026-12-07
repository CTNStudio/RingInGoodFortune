package io.github.ctnstudio.ringingoodfortune.common.entity.physics;

import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public abstract class PhysicsPropEntity extends Entity {
    private static final double SETTLE_SPEED_Y = 0.14;
    private static final double SETTLE_SPEED_HORIZ_SQR = 0.0025;
    private static final double PUSH_STRENGTH = 0.045;
    private static final double SUPPORT_REACH = 0.06;
    private static final double SUPPORT_STEP = 0.16;
    private static final String ANG_VEL_X_TAG = "AngVelX";
    private static final String ANG_VEL_Y_TAG = "AngVelY";
    private static final String ANG_VEL_Z_TAG = "AngVelZ";
    private static final String AIRBORNE_TAG = "Airborne";
    private static final String ROT_X_TAG = "RotX";
    private static final String ROT_Y_TAG = "RotY";
    private static final String ROT_Z_TAG = "RotZ";
    private static final String BASIN_LANDING_POSE_TAG = "BasinLandingPose";

    private static final EntityDataAccessor<Float> ANG_VEL_X = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANG_VEL_Y = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANG_VEL_Z = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> AIRBORNE = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BASIN_LANDING_POSE = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Vector3f> CONTACT_ROTATION = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.VECTOR3);

    private long lastBlastTick = -10L;
    private float rotX;
    private float rotY;
    private float rotZ;
    private float prevRotX;
    private float prevRotY;
    private float prevRotZ;
    private boolean receivedContactRotation;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;

    protected PhysicsPropEntity(EntityType<? extends PhysicsPropEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ANG_VEL_X, 0.0F);
        builder.define(ANG_VEL_Y, 0.0F);
        builder.define(ANG_VEL_Z, 0.0F);
        builder.define(AIRBORNE, false);
        builder.define(BASIN_LANDING_POSE, false);
        builder.define(CONTACT_ROTATION, new Vector3f());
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

    public boolean isAirborne() {
        return entityData.get(AIRBORNE);
    }

    public void setAirborne(boolean airborne) {
        entityData.set(AIRBORNE, airborne);
    }

    public float getRenderRotX(float partialTick) {
        return Mth.rotLerp(partialTick, prevRotX, rotX);
    }

    public float getRenderRotY(float partialTick) {
        return Mth.rotLerp(partialTick, prevRotY, rotY);
    }

    public float getRenderRotZ(float partialTick) {
        return Mth.rotLerp(partialTick, prevRotZ, rotZ);
    }

    protected double getPhysicsGravity() {
        return 0.05;
    }

    protected double getAirDrag() {
        return 0.985;
    }

    protected double getBounceRestitution() {
        return 0.35;
    }

    protected double getTangentDamping() {
        return 0.72;
    }

    protected double getGroundFriction() {
        return 0.62;
    }

    protected boolean shouldSimulatePhysics() {
        return true;
    }

    protected boolean usesBasinLandingPose() {
        return false;
    }

    protected boolean skipsFreePropPhysics() {
        return false;
    }

    protected void onPhysicsImpact(Vec3 oldVel, Vec3 newVel, boolean hitGround, boolean hitWall) {}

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
        return !isRemoved();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpSteps = Math.max(steps, 3);
    }

    public boolean applyBlastImpulse(Vec3 blastPos, float power, float upwardScale, float spinScale) {
        long gameTime = level().getGameTime();
        if (gameTime - lastBlastTick <= 1L) {
            return false;
        }
        lastBlastTick = gameTime;

        Vec3 delta = position().subtract(blastPos);
        double horizDist = Math.hypot(delta.x, delta.z);
        double dirX = horizDist > 1.0E-4 ? delta.x / horizDist : 0.0;
        double dirZ = horizDist > 1.0E-4 ? delta.z / horizDist : 0.0;

        double powerScale = Mth.clamp(power / 2.0, 0.75, 2.2);
        double horizSpeed = (0.16 + random.nextDouble() * 0.14) * powerScale;
        double vx = dirX * horizSpeed + (random.nextDouble() - 0.5) * 0.18 * powerScale;
        double vy = getBlastVerticalSpeed(powerScale, upwardScale);
        double vz = dirZ * horizSpeed + (random.nextDouble() - 0.5) * 0.18 * powerScale;

        setDeltaMovement(vx, vy, vz);
        setOnGround(false);
        this.hasImpulse = true;
        this.hurtMarked = true;
        setAirborne(true);
        if (usesBasinLandingPose()) {
            entityData.set(BASIN_LANDING_POSE, false);
        }

        float angX = (float) ((dirZ * 18.0 + (random.nextDouble() - 0.5) * 26.0) * powerScale * spinScale);
        float angY = (float) (((random.nextDouble() - 0.5) * 32.0) * powerScale * spinScale);
        float angZ = (float) ((-dirX * 18.0 + (random.nextDouble() - 0.5) * 26.0) * powerScale * spinScale);
        setAngularVelocity(angX, angY, angZ);
        return true;
    }

    protected double getBlastVerticalSpeed(double powerScale, float upwardScale) {
        return (0.78 + random.nextDouble() * 0.28) * powerScale * upwardScale;
    }

    @Override
    public void tick() {
        super.tick();

        if (!receivedContactRotation) {
            prevRotX = rotX;
            prevRotY = rotY;
            prevRotZ = rotZ;
        }

        if (level().isClientSide) {
            receivedContactRotation = false;
            if (lerpSteps > 0) {
                double nextX = getX() + (lerpX - getX()) / lerpSteps;
                double nextY = getY() + (lerpY - getY()) / lerpSteps;
                double nextZ = getZ() + (lerpZ - getZ()) / lerpSteps;
                lerpSteps--;
                setPos(nextX, nextY, nextZ);
            }
            return;
        }

        tickFreePhysics(getAngVelX(), getAngVelY(), getAngVelZ());
        if (rotX != prevRotX || rotY != prevRotY || rotZ != prevRotZ) {
            syncContactRotation();
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (!level().isClientSide || !CONTACT_ROTATION.equals(accessor)) {
            return;
        }

        Vector3f rotation = entityData.get(CONTACT_ROTATION);
        prevRotX = tickCount <= 1 ? rotation.x : rotX;
        prevRotY = tickCount <= 1 ? rotation.y : rotY;
        prevRotZ = tickCount <= 1 ? rotation.z : rotZ;
        rotX = rotation.x;
        rotY = rotation.y;
        rotZ = rotation.z;
        receivedContactRotation = true;
    }

    private void syncContactRotation() {
        entityData.set(CONTACT_ROTATION, new Vector3f(rotX, rotY, rotZ));
    }

    private void tickFreePhysics(float angX, float angY, float angZ) {
        if (skipsFreePropPhysics() || !shouldSimulatePhysics()) {
            return;
        }

        pushNearbyEntities();

        Entity support = findSupportEntity();
        boolean supported = onGround() || support != null;
        if (!isAirborne() && supported && getDeltaMovement().lengthSqr() < 1.0E-4) {
            if (support != null) {
                double dx = support.getX() - support.xo;
                double dz = support.getZ() - support.zo;
                if (dx * dx + dz * dz > 1.0E-6) {
                    move(MoverType.SELF, new Vec3(dx, 0.0, dz));
                }
            }
            if (hasSupportBelow()) {
                if (usesBasinLandingPose()) {
                    settleOnSurface(0.0, 0.0, angX, angY, angZ);
                } else {
                    setDeltaMovement(Vec3.ZERO);
                    relaxTiltToFlat();
                }
                if (support != null && !hasBlockSupport()) {
                    landOnEntity(getY());
                }
                return;
            }
        }

        rotX = Mth.wrapDegrees(rotX + angX);
        rotY = Mth.wrapDegrees(rotY + angY);
        rotZ = Mth.wrapDegrees(rotZ + angZ);

        Vec3 prevVel = getDeltaMovement();
        double drag = getAirDrag();
        double vx = prevVel.x * drag;
        double vy = prevVel.y - getPhysicsGravity();
        double vz = prevVel.z * drag;

        double startY = getY();
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());

        boolean hitWall = false;
        boolean hitGround = false;
        Vec3 postMove = getDeltaMovement();
        double nextVx = postMove.x;
        double nextVy = postMove.y;
        double nextVz = postMove.z;
        double restitution = getBounceRestitution();

        if (horizontalCollision) {
            if (Math.abs(vx) > 0.04 && Math.abs(postMove.x) < 1.0E-4) {
                nextVx = -vx * restitution;
                nextVz *= getTangentDamping();
                hitWall = true;
            }
            if (Math.abs(vz) > 0.04 && Math.abs(postMove.z) < 1.0E-4) {
                nextVz = -vz * restitution;
                nextVx *= getTangentDamping();
                hitWall = true;
            }
            if (hitWall) {
                setAngularVelocity(angX * 0.72F, angY * 0.72F, angZ * 0.72F);
            }
        }

        if (verticalCollision && !onGround() && vy > 0.04) {
            nextVy = -vy * restitution;
            setAngularVelocity(angX * 0.72F, angY * 0.72F, angZ * 0.72F);
            hitWall = true;
        }

        boolean groundedNow = vy <= 0.0 && (hasBlockSupport() || landOnEntity(startY));
        if (groundedNow) {
            double friction = getGroundFriction();
            if (Math.abs(prevVel.y) > SETTLE_SPEED_Y) {
                double bounceY = -prevVel.y * restitution;
                if (bounceY > 0.04) {
                    if (usesBasinLandingPose()) {
                        entityData.set(BASIN_LANDING_POSE, false);
                    }
                    setDeltaMovement(nextVx * friction, bounceY, nextVz * friction);
                    setOnGround(false);
                    setAngularVelocity(angX * 0.55F, angY * 0.55F, angZ * 0.55F);
                    hitGround = true;
                } else {
                    settleOnSurface(nextVx * friction, nextVz * friction, angX, angY, angZ);
                    hitGround = true;
                }
            } else {
                settleOnSurface(nextVx * friction, nextVz * friction, angX, angY, angZ);
            }
        } else {
            if (usesBasinLandingPose()) {
                entityData.set(BASIN_LANDING_POSE, false);
            }
            if (hitWall) {
                setDeltaMovement(nextVx, nextVy, nextVz);
            }
        }

        if (hitGround || hitWall) {
            this.hurtMarked = true;
            onPhysicsImpact(prevVel, getDeltaMovement(), hitGround, hitWall);
        }
    }

    private void settleOnSurface(double settledVx, double settledVz, float angX, float angY, float angZ) {
        boolean levelTilt = usesBasinLandingPose();
        if (levelTilt) {
            entityData.set(BASIN_LANDING_POSE, true);
        }
        if (settledVx * settledVx + settledVz * settledVz < SETTLE_SPEED_HORIZ_SQR) {
            setDeltaMovement(Vec3.ZERO);
            setAirborne(false);
            setAngularVelocity(0.0F, 0.0F, 0.0F);
            relaxTiltToFlat();
        } else {
            setDeltaMovement(settledVx, 0.0, settledVz);
            if (levelTilt) {
                setAngularVelocity(0.0F, 0.0F, 0.0F);
                relaxTiltToFlat();
            } else {
                setAngularVelocity(angX * 0.5F, angY * 0.5F, angZ * 0.5F);
            }
        }
    }

    private void pushNearbyEntities() {
        OrientedBox contactBox = EntityContactBoxes.at(this);
        AABB ownBox = contactBox.bounds();
        List<Entity> nearby = level().getEntities(this, ownBox.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                entity -> entity.isAlive() && !entity.isSpectator() && !isPassengerOfSameVehicle(entity));
        for (Entity other : nearby) {
            OrientedBox otherContact = EntityContactBoxes.at(other);
            AABB otherBox = otherContact.bounds();
            if (otherBox.minY >= ownBox.maxY - 0.12 || ownBox.minY >= otherBox.maxY - 0.12
                    || !contactBox.intersects(otherContact)) {
                continue;
            }
            double dx = getX() - other.getX();
            double dz = getZ() - other.getZ();
            double dist = Math.hypot(dx, dz);
            if (dist < 1.0E-4) {
                dx = 0.05;
                dz = 0.0;
                dist = 0.05;
            }
            double pushX = (dx / dist) * PUSH_STRENGTH;
            double pushZ = (dz / dist) * PUSH_STRENGTH;
            setDeltaMovement(getDeltaMovement().add(pushX, 0.0, pushZ));
            this.hurtMarked = true;
            if (other instanceof PhysicsPropEntity) {
                other.setDeltaMovement(other.getDeltaMovement().add(-pushX * 0.5, 0.0, -pushZ * 0.5));
                other.hurtMarked = true;
            }
        }
    }

    @Nullable
    protected Entity findSupportEntity() {
        SurfaceContact support = findSurfaceContact(SUPPORT_STEP);
        return support == null ? null : support.entity;
    }

    @Nullable
    private SurfaceContact findSurfaceContact(double raise) {
        OrientedBox start = EntityContactBoxes.atOffset(this, new Vec3(0.0, raise, 0.0));
        Vec3 down = new Vec3(0.0, -raise - SUPPORT_REACH, 0.0);
        AABB query = start.bounds().expandTowards(down).inflate(EntityContactBoxes.BROAD_PHASE_MARGIN);
        List<Entity> candidates = level().getEntities(this, query,
                entity -> entity.isAlive() && entity.canBeCollidedWith() && !isPassengerOfSameVehicle(entity));
        SurfaceContact nearest = null;
        for (Entity candidate : candidates) {
            double hit = start.sweep(EntityContactBoxes.at(candidate), down);
            if (hit > 0.0 && hit <= 1.0) {
                double lift = raise + down.y * hit;
                if (nearest == null || lift > nearest.lift) {
                    nearest = new SurfaceContact(candidate, lift);
                }
            }
        }
        return nearest;
    }

    private boolean landOnEntity(double startY) {
        SurfaceContact contact = findSurfaceContact(Math.max(SUPPORT_STEP, startY - getY() + SUPPORT_REACH));
        if (contact == null) {
            return false;
        }

        AABB path = getBoundingBox().expandTowards(0.0, contact.lift, 0.0);
        if (level().getBlockCollisions(this, path).iterator().hasNext()) {
            return false;
        }

        setPos(getX(), getY() + contact.lift, getZ());
        return true;
    }

    protected boolean hasSupportBelow() {
        return hasBlockSupport() || findSupportEntity() != null;
    }

    private boolean hasBlockSupport() {
        return level().getBlockCollisions(this, getBoundingBox().move(0.0, -0.05, 0.0)).iterator().hasNext();
    }

    private static final class SurfaceContact {
        private final Entity entity;
        private final double lift;

        private SurfaceContact(Entity entity, double lift) {
            this.entity = entity;
            this.lift = lift;
        }
    }

    protected void relaxTiltToFlat() {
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

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setAngularVelocity(tag.getFloat(ANG_VEL_X_TAG), tag.getFloat(ANG_VEL_Y_TAG), tag.getFloat(ANG_VEL_Z_TAG));
        setAirborne(tag.getBoolean(AIRBORNE_TAG));
        prevRotX = rotX = tag.getFloat(ROT_X_TAG);
        prevRotY = rotY = tag.getFloat(ROT_Y_TAG);
        prevRotZ = rotZ = tag.getFloat(ROT_Z_TAG);
        entityData.set(BASIN_LANDING_POSE, tag.getBoolean(BASIN_LANDING_POSE_TAG));
        syncContactRotation();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat(ANG_VEL_X_TAG, getAngVelX());
        tag.putFloat(ANG_VEL_Y_TAG, getAngVelY());
        tag.putFloat(ANG_VEL_Z_TAG, getAngVelZ());
        tag.putBoolean(AIRBORNE_TAG, isAirborne());
        tag.putFloat(ROT_X_TAG, rotX);
        tag.putFloat(ROT_Y_TAG, rotY);
        tag.putFloat(ROT_Z_TAG, rotZ);
        tag.putBoolean(BASIN_LANDING_POSE_TAG, entityData.get(BASIN_LANDING_POSE));
    }
}
