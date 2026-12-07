package io.github.ctnstudio.ringingoodfortune.common.entity.physics;

import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.collision.PropPoseUtil;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public abstract class PhysicsPropEntity extends Entity {
    private @Nullable Entity topSupport;
    private Vec3 lastSupportPosition = Vec3.ZERO;
    private static final double SETTLE_SPEED_Y = 0.14;
    private static final double GROUND_IMPACT_SPEED_Y = 0.08;
    private static final double SETTLE_SPEED_HORIZ_SQR = 0.0025;
    private static final double PUSH_STRENGTH = 0.045;
    private static final double SUPPORT_REACH = 0.06;
    private static final double SUPPORT_STEP = 0.16;
    private static final int ROTATION_CORRECTION_INTERVAL = 10;
    private static final String ANG_VEL_X_TAG = "AngVelX";
    private static final String ANG_VEL_Y_TAG = "AngVelY";
    private static final String ANG_VEL_Z_TAG = "AngVelZ";
    private static final String AIRBORNE_TAG = "Airborne";
    private static final String ROT_X_TAG = "RotX";
    private static final String ROT_Y_TAG = "RotY";
    private static final String ROT_Z_TAG = "RotZ";
    private static final String ROT_W_TAG = "RotW";
    private static final String GROUND_OFFSET_TAG = "GroundOffset";

    private static final EntityDataAccessor<Float> ANG_VEL_X = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANG_VEL_Y = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ANG_VEL_Z = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> AIRBORNE = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Quaternionf> CONTACT_ROTATION = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Float> CONTACT_GROUND_OFFSET = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Optional<UUID>> CONTACT_SUPPORT = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private long lastBlastTick = -10L;
    private final Quaternionf rotation = new Quaternionf();
    private final Quaternionf previousRotation = new Quaternionf();
    private boolean receivedContactRotation;
    private float groundOffset;
    private float previousGroundOffset;
    private boolean receivedGroundOffset;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;

    protected PhysicsPropEntity(EntityType<? extends PhysicsPropEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        refreshContactBoundingBox();
    }

    @Override
    protected AABB makeBoundingBox() {
        if (rotation == null || previousRotation == null || entityData == null) {
            return super.makeBoundingBox();
        }
        return EntityContactBoxes.at(this).bounds();
    }

    protected final void refreshContactBoundingBox() {
        if (rotation != null && previousRotation != null && entityData != null) {
            setBoundingBox(EntityContactBoxes.at(this).bounds());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ANG_VEL_X, 0.0F);
        builder.define(ANG_VEL_Y, 0.0F);
        builder.define(ANG_VEL_Z, 0.0F);
        builder.define(AIRBORNE, false);
        builder.define(CONTACT_ROTATION, new Quaternionf());
        builder.define(CONTACT_GROUND_OFFSET, 0.0F);
        builder.define(CONTACT_SUPPORT, Optional.empty());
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
        boolean spinning = hasSpin(getAngVelX(), getAngVelY(), getAngVelZ());
        entityData.set(ANG_VEL_X, velX);
        entityData.set(ANG_VEL_Y, velY);
        entityData.set(ANG_VEL_Z, velZ);
        if (!level().isClientSide && spinning != hasSpin(velX, velY, velZ)) {
            syncContactRotation();
        }
    }

    public boolean isAirborne() {
        return entityData.get(AIRBORNE);
    }

    public void setAirborne(boolean airborne) {
        entityData.set(AIRBORNE, airborne);
    }

    public float getRenderRotX(float partialTick) {
        return (float) Math.toDegrees(getPhysicsRotation(partialTick).getEulerAnglesYXZ(new Vector3f()).x);
    }

    public float getRenderRotY(float partialTick) {
        return (float) Math.toDegrees(getPhysicsRotation(partialTick).getEulerAnglesYXZ(new Vector3f()).y);
    }

    public float getRenderRotZ(float partialTick) {
        return (float) Math.toDegrees(getPhysicsRotation(partialTick).getEulerAnglesYXZ(new Vector3f()).z);
    }

    public Quaternionf getPhysicsRotation(float partialTick) {
        return previousRotation.slerp(rotation, partialTick, new Quaternionf());
    }

    public void setPhysicsRotation(Quaternionf initialRotation) {
        if (!level().isClientSide) {
            rotation.set(initialRotation).normalize();
            previousRotation.set(rotation);
            syncContactRotation();
            refreshContactBoundingBox();
        }
    }

    protected final void freezePhysicsRotation() {
        if (!level().isClientSide) {
            previousRotation.set(rotation);
            setAngularVelocity(0.0F, 0.0F, 0.0F);
            syncContactRotation();
        }
    }

    public float getContactGroundOffset(float partialTick) {
        return Mth.lerp(partialTick, previousGroundOffset, groundOffset);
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

    protected boolean shouldAlignRestingRotation() {
        return true;
    }

    protected boolean usesBasinLandingPose() {
        return false;
    }

    protected boolean skipsFreePropPhysics() {
        return false;
    }

    protected void onPhysicsImpact(Vec3 oldVel, Vec3 newVel, boolean hitGround, boolean hitWall) {}

    protected void onPropContact(PhysicsPropEntity other, Vec3 velocity) {}

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean participatesInObbContact() {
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
        double vy = getBlastVerticalSpeed(power, upwardScale);
        double vz = dirZ * horizSpeed + (random.nextDouble() - 0.5) * 0.18 * powerScale;

        setDeltaMovement(vx, vy, vz);
        setTopSupport(null);
        setOnGround(false);
        this.hasImpulse = true;
        this.hurtMarked = true;
        setAirborne(true);
        setContactGroundOffset(0.0F);

        float angX = (float) ((dirZ * 18.0 + (random.nextDouble() - 0.5) * 26.0) * powerScale * spinScale);
        float angY = (float) (((random.nextDouble() - 0.5) * 32.0) * powerScale * spinScale);
        float angZ = (float) ((-dirX * 18.0 + (random.nextDouble() - 0.5) * 26.0) * powerScale * spinScale);
        setAngularVelocity(angX, angY, angZ);
        syncContactRotation();
        return true;
    }

    protected double getBlastVerticalSpeed(double power, float upwardScale) {
        return Mth.clamp(0.22 + power * 0.11 + random.nextDouble() * 0.05, 0.34, 0.85) * upwardScale;
    }

    @Override
    public void tick() {
        super.tick();

        if (!receivedContactRotation) {
            previousRotation.set(rotation);
        }
        if (!receivedGroundOffset) {
            previousGroundOffset = groundOffset;
        }

        if (level().isClientSide) {
            if (!receivedContactRotation && tickCount > 1 && !skipsFreePropPhysics() && shouldSimulatePhysics()) {
                advanceRotation(getAngVelX(), getAngVelY(), getAngVelZ());
            }
            receivedContactRotation = false;
            receivedGroundOffset = false;
            if (lerpSteps > 0) {
                double nextX = getX() + (lerpX - getX()) / lerpSteps;
                double nextY = getY() + (lerpY - getY()) / lerpSteps;
                double nextZ = getZ() + (lerpZ - getZ()) / lerpSteps;
                lerpSteps--;
                setPos(nextX, nextY, nextZ);
            }
            refreshContactBoundingBox();
            return;
        }

        tickFreePhysics(getAngVelX(), getAngVelY(), getAngVelZ());
        if (!rotation.equals(previousRotation)
                && (!hasSpin(getAngVelX(), getAngVelY(), getAngVelZ()) || tickCount % ROTATION_CORRECTION_INTERVAL == 0)) {
            syncContactRotation();
        }
        refreshContactBoundingBox();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (!level().isClientSide) {
            return;
        }

        if (CONTACT_ROTATION.equals(accessor)) {
            Quaternionf updated = entityData.get(CONTACT_ROTATION);
            previousRotation.set(tickCount <= 1 ? updated : rotation);
            rotation.set(updated);
            receivedContactRotation = true;
            refreshContactBoundingBox();
        } else if (CONTACT_GROUND_OFFSET.equals(accessor)) {
            float updated = entityData.get(CONTACT_GROUND_OFFSET);
            previousGroundOffset = tickCount <= 1 ? updated : groundOffset;
            groundOffset = updated;
            receivedGroundOffset = true;
            refreshContactBoundingBox();
        }
    }

    private void syncContactRotation() {
        entityData.set(CONTACT_ROTATION, new Quaternionf(rotation), true);
    }

    private static boolean hasSpin(float angX, float angY, float angZ) {
        return angX != 0.0F || angY != 0.0F || angZ != 0.0F;
    }

    private void advanceRotation(float angX, float angY, float angZ) {
        if (hasSpin(angX, angY, angZ)) {
            rotation.premul(PropPoseUtil.fromDegrees(angX, angY, angZ)).normalize();
            refreshContactBoundingBox();
        }
    }

    private void setContactGroundOffset(float offset) {
        groundOffset = Math.abs(offset) < 1.0E-6F ? 0.0F : offset;
        entityData.set(CONTACT_GROUND_OFFSET, groundOffset);
        refreshContactBoundingBox();
    }

    private void tickFreePhysics(float angX, float angY, float angZ) {
        if (skipsFreePropPhysics() || !shouldSimulatePhysics()) {
            return;
        }

        pushNearbyEntities();
        if (topSupport != null && (isAirborne() || getDeltaMovement().lengthSqr() >= 1.0E-4 || !followTopSupport(topSupport))) {
            setTopSupport(null);
        }

        Entity support = findSupportEntity();
        boolean supported = onGround() || support != null;
        if (!isAirborne() && supported && getDeltaMovement().lengthSqr() < 1.0E-4) {
            if (support != topSupport) {
                setTopSupport(support);
            }
            if (hasSupportBelow()) {
                settleOnSurface(0.0, 0.0, angX, angY, angZ, hasBlockSupport());
                return;
            }
        }

        advanceRotation(angX, angY, angZ);

        Vec3 prevVel = getDeltaMovement();
        double drag = getAirDrag();
        double vx = prevVel.x * drag;
        double vy = prevVel.y - getPhysicsGravity();
        double vz = prevVel.z * drag;
        double bottom = getBoundingBox().minY;
        double surface = Math.max(fluidSurface(bottom), fluidSurface(bottom + Math.min(0.0, vy)));
        boolean floating = Double.isFinite(surface) && bottom + vy <= surface;
        if (floating) {
            double toSurface = surface - bottom;
            vy = Math.min(toSurface, 0.2);
            vx *= 0.8;
            vz *= 0.8;
        }

        double startY = getY();
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (floating) {
            setAirborne(false);
            setDeltaMovement(getDeltaMovement().x, 0.0, getDeltaMovement().z);
            setAngularVelocity(0.0F, 0.0F, 0.0F);
            setTopSupport(null);
            return;
        }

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

        boolean blockSupported = vy <= 0.0 && hasBlockSupport();
        if (!blockSupported) {
            setContactGroundOffset(0.0F);
        }
        boolean groundedNow = vy <= 0.0 && (blockSupported || landOnEntity(startY));
        if (groundedNow) {
            if (blockSupported) {
                setTopSupport(null);
            }
            double friction = getGroundFriction();
            if (Math.abs(prevVel.y) > SETTLE_SPEED_Y) {
                double bounceY = -prevVel.y * restitution;
                if (bounceY > 0.04) {
                    setTopSupport(null);
                    setContactGroundOffset(0.0F);
                    setDeltaMovement(nextVx * friction, bounceY, nextVz * friction);
                    setOnGround(false);
                    setAngularVelocity(angX * 0.55F, angY * 0.55F, angZ * 0.55F);
                    hitGround = true;
                } else {
                    settleOnSurface(nextVx * friction, nextVz * friction, angX, angY, angZ, blockSupported);
                    hitGround = true;
                }
            } else {
                settleOnSurface(nextVx * friction, nextVz * friction, angX, angY, angZ, blockSupported);
                if (Math.abs(prevVel.y) > GROUND_IMPACT_SPEED_Y) {
                    hitGround = true;
                }
            }
        } else {
            if (hitWall) {
                setDeltaMovement(nextVx, nextVy, nextVz);
            }
        }

        if (hitGround || hitWall) {
            syncContactRotation();
            this.hurtMarked = true;
            onPhysicsImpact(prevVel, getDeltaMovement(), hitGround, hitWall);
        }
    }

    protected @Nullable TagKey<Fluid> floatingFluid() {
        return null;
    }

    private double fluidSurface(double bottom) {
        TagKey<Fluid> fluid = floatingFluid();
        if (fluid == null) {
            return Double.NEGATIVE_INFINITY;
        }
        BlockPos pos = BlockPos.containing(getX(), bottom - 0.06, getZ());
        if (!level().hasChunkAt(pos)) {
            return Double.NEGATIVE_INFINITY;
        }
        FluidState state = level().getFluidState(pos);
        if (!state.is(fluid)) {
            return Double.NEGATIVE_INFINITY;
        }
        BlockPos above = pos.above();
        return level().getFluidState(above).is(fluid) ? pos.getY() + 1.0 : pos.getY() + state.getHeight(level(), pos);
    }

    public final boolean hasTopSupport(Entity entity) {
        return level().isClientSide ? entityData.get(CONTACT_SUPPORT).filter(entity.getUUID()::equals).isPresent()
                : topSupport == entity;
    }

    protected final @Nullable Entity topSupport() {
        return topSupport;
    }

    public final void setTopSupport(@Nullable Entity entity) {
        if (topSupport == entity) {
            return;
        }
        topSupport = entity;
        lastSupportPosition = entity == null ? Vec3.ZERO : entity.position();
        entityData.set(CONTACT_SUPPORT, entity == null ? Optional.empty() : Optional.of(entity.getUUID()));
    }

    public final boolean followTopSupport(Entity support) {
        if (topSupport != support || !canStandOn(support) || support.level() != level()
                || getDeltaMovement().lengthSqr() >= 1.0E-4) {
            return false;
        }
        Vec3 delta = support.position().subtract(lastSupportPosition);
        AABB own = EntityContactBoxes.at(this).bounds();
        AABB surface = support.getBoundingBox();
        AABB previous = surface.move(delta.scale(-1.0));
        if (Math.abs(own.minY - previous.maxY) > SUPPORT_REACH
                || !overlapsFootprint(own, previous) || !overlapsFootprint(own, surface)) {
            return false;
        }
        if (delta.lengthSqr() > 1.0E-10) {
            Vec3 destination = position().add(delta);
            if (!level().hasChunkAt(BlockPos.containing(destination))) {
                return false;
            }
            move(MoverType.SELF, delta);
            if (position().distanceToSqr(destination) > 1.0E-8) {
                return false;
            }
        }
        lastSupportPosition = support.position();
        return true;
    }

    protected boolean supportsPropTop() {
        return participatesInObbContact();
    }

    private boolean canStandOn(Entity entity) {
        return entity.isAlive() && !isPassengerOfSameVehicle(entity) && (entity instanceof PrimedTnt
                || (entity instanceof PhysicsPropEntity prop ? prop.supportsPropTop() : entity.canBeCollidedWith()));
    }

    private static boolean overlapsFootprint(AABB first, AABB second) {
        return first.maxX > second.minX && first.minX < second.maxX
                && first.maxZ > second.minZ && first.minZ < second.maxZ;
    }

    private void settleOnSurface(double settledVx, double settledVz, float angX, float angY, float angZ,
            boolean blockSupported) {
        boolean stopped = settledVx * settledVx + settledVz * settledVz < SETTLE_SPEED_HORIZ_SQR;
        if (stopped) {
            setDeltaMovement(Vec3.ZERO);
            setAirborne(false);
        } else {
            setDeltaMovement(settledVx, 0.0, settledVz);
        }

        if (stopped || usesBasinLandingPose()) {
            setAngularVelocity(0.0F, 0.0F, 0.0F);
            settleRotation(blockSupported);
        } else {
            setAngularVelocity(angX * 0.5F, angY * 0.5F, angZ * 0.5F);
        }
    }

    private void settleRotation(boolean blockSupported) {
        double previousBottom = EntityContactBoxes.at(this).bounds().minY;
        if (shouldAlignRestingRotation()) {
            rotation.set(PropPoseUtil.nearestStableRotation(rotation));
        }
        if (blockSupported) {
            alignContactBoxToBlock();
            return;
        }
        setContactGroundOffset(0.0F);
        double bottom = EntityContactBoxes.at(this).bounds().minY;
        double lift = previousBottom - bottom;
        if (Math.abs(lift) > 1.0E-6 && !level().getBlockCollisions(this,
                getBoundingBox().expandTowards(0.0, lift, 0.0)).iterator().hasNext()) {
            setPos(getX(), getY() + lift, getZ());
        }
        landOnEntity(getY());
    }

    protected void refreshContactGroundOffsetAtRest() {
        if (!level().isClientSide && hasBlockSupport()) {
            alignContactBoxToBlock();
        }
    }

    private void alignContactBoxToBlock() {
        double bottom = EntityContactBoxes.at(this).bounds().minY;
        setContactGroundOffset((float) (getY() + groundOffset - bottom));
    }

    private void pushNearbyEntities() {
        OrientedBox contactBox = EntityContactBoxes.at(this);
        AABB ownBox = contactBox.bounds();
        List<Entity> nearby = level().getEntities(this, ownBox.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                entity -> entity.isAlive() && !entity.isSpectator() && !isPassengerOfSameVehicle(entity));
        for (Entity other : nearby) {
            if (hasTopSupport(other) || (other instanceof PhysicsPropEntity prop && prop.hasTopSupport(this))) {
                continue;
            }
            OrientedBox otherContact = EntityContactBoxes.at(other);
            AABB otherBox = otherContact.bounds();
            if (otherBox.minY >= ownBox.maxY - 0.12 || ownBox.minY >= otherBox.maxY - 0.12
                    || !contactBox.intersects(otherContact)) {
                continue;
            }
            if (other instanceof PhysicsPropEntity prop) {
                onPropContact(prop, getDeltaMovement());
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
        List<Entity> candidates = level().getEntities(this, query, this::canStandOn);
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
        setTopSupport(contact.entity);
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

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setAngularVelocity(tag.getFloat(ANG_VEL_X_TAG), tag.getFloat(ANG_VEL_Y_TAG), tag.getFloat(ANG_VEL_Z_TAG));
        setAirborne(tag.getBoolean(AIRBORNE_TAG));
        if (tag.contains(ROT_W_TAG)) {
            setPhysicsRotation(new Quaternionf(tag.getFloat(ROT_X_TAG), tag.getFloat(ROT_Y_TAG),
                    tag.getFloat(ROT_Z_TAG), tag.getFloat(ROT_W_TAG)));
        } else {
            setPhysicsRotation(PropPoseUtil.fromDegrees(tag.getFloat(ROT_X_TAG), tag.getFloat(ROT_Y_TAG),
                    tag.getFloat(ROT_Z_TAG)));
        }
        setContactGroundOffset(tag.getFloat(GROUND_OFFSET_TAG));
        previousGroundOffset = groundOffset;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat(ANG_VEL_X_TAG, getAngVelX());
        tag.putFloat(ANG_VEL_Y_TAG, getAngVelY());
        tag.putFloat(ANG_VEL_Z_TAG, getAngVelZ());
        tag.putBoolean(AIRBORNE_TAG, isAirborne());
        tag.putFloat(ROT_X_TAG, rotation.x);
        tag.putFloat(ROT_Y_TAG, rotation.y);
        tag.putFloat(ROT_Z_TAG, rotation.z);
        tag.putFloat(ROT_W_TAG, rotation.w);
        tag.putFloat(GROUND_OFFSET_TAG, groundOffset);
    }
}
