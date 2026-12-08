package io.github.ctnstudio.ringingoodfortune.common.entity.physics;

import io.github.ctnstudio.ringingoodfortune.events.EntityGlueTickEvents;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import io.github.ctnstudio.ringingoodfortune.util.collision.PropPoseUtil;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public abstract class PhysicsPropEntity extends Entity {
    private @Nullable Entity topSupport;
    private Vec3 lastSupportPosition = Vec3.ZERO;
    private static final double SETTLE_SPEED_Y = 0.14;
    private static final double GROUND_IMPACT_SPEED_Y = 0.08;
    private static final double SETTLE_SPEED_HORIZ_SQR = 0.0025;
    private static final double PROP_RESTITUTION = 0.10;
    private static final double PROP_CONTACT_FRICTION = 0.30;
    private static final double MAX_CONTACT_SEPARATION = 0.20;
    private static final double SUPPORT_REACH = 0.06;
    private static final double SUPPORT_STEP = 0.16;
    private static final int MAX_SUB_STEPS = 4;
    private static final int MAX_BLOCK_SOLVE_ITERATIONS = 3;
    private static final double MIN_HALF_EXTENT_FLOOR = 0.05;
    private static final double SUB_STEP_EXTENT_RATIO = 0.75;
    private static final double BLOCK_TOP_GUARD_MARGIN = 0.15;
    private static final double BLOCK_MTV_SKIN = 1.0E-4;
    private static final float SLEEP_SPIN_SQR = 0.25F;
    private static final double CONTACT_TORQUE_SCALE = 0.55;
    private static final double IMPACT_IMPULSE_FACTOR = 0.6;
    private static final double MAX_CONTACT_TORQUE_DEG = 20.0;
    private static final float MAX_ANGULAR_SPEED_DEG = 45.0F;
    private static final double STATIC_EQUILIBRIUM_LEVER_SQR = 1.0E-4;
    private static final double UPWARD_NORMAL_RATIO = 0.5;
    private static final double CARRY_PROBE_DEPTH = 0.12;
    private static final float CLIENT_ROTATION_CORRECTION = 0.35F;
    private static final float CLIENT_ROTATION_CONVERGED_DOT = 0.999999F;
    private static final String ANG_VEL_X_TAG = "AngVelX";
    private static final String ANG_VEL_Y_TAG = "AngVelY";
    private static final String ANG_VEL_Z_TAG = "AngVelZ";
    private static final String AIRBORNE_TAG = "Airborne";
    private static final String ROT_X_TAG = "RotX";
    private static final String ROT_Y_TAG = "RotY";
    private static final String ROT_Z_TAG = "RotZ";
    private static final String ROT_W_TAG = "RotW";
    private static final String BLOCK_GLUE_TAG = "BlockGlue";
    private static final String ENTITY_GLUE_TAG = "EntityGlue";
    private static final double GLUE_SURFACE_TOLERANCE = 0.001;
    private static final double DEFAULT_GLUE_STRETCH = 0.65;
    private static final double GLUE_SPRING = 0.28;
    private static final double GLUE_DAMPING = 0.36;
    private static final double GLUE_GRAVITY_SCALE = 0.35;
    private static final double GLUE_REACTION_SCALE = 0.42;
    private static final double GLUE_ANGULAR_REACTION = 0.30;
    private static final double MAX_GLUE_IMPULSE = 0.22;
    private static final double MAX_GLUE_SPIN_STEP = 5.0;
    private static final double GLUE_ANGULAR_SPRING = 0.20;
    private static final double GLUE_ANGULAR_DAMPING = 0.50;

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
    private static final EntityDataAccessor<Optional<UUID>> CONTACT_SUPPORT = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> GLUED = SynchedEntityData.defineId(
            PhysicsPropEntity.class, EntityDataSerializers.BOOLEAN);

    private BlockPos glueBlock;
    private Vec3 glueHitPoint;
    private Direction glueFace;
    private @Nullable EntityGlueAnchor entityGlue;
    private @Nullable GluePose glueTarget;
    private Vec3 glueTargetVelocity = Vec3.ZERO;
    private long lastBlastTick = -10L;
    private final Quaternionf rotation = new Quaternionf();
    private final Quaternionf previousRotation = new Quaternionf();
    private final Quaternionf clientRotationTarget = new Quaternionf();
    private boolean clientRotationAnchored;
    private boolean correctingClientRotation;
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
        builder.define(CONTACT_SUPPORT, Optional.empty());
        builder.define(GLUED, false);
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
        rotation.set(initialRotation).normalize();
        previousRotation.set(rotation);
        if (!level().isClientSide) {
            syncContactRotation();
        }
        refreshContactBoundingBox();
    }

    protected final void freezePhysicsRotation() {
        if (!level().isClientSide) {
            previousRotation.set(rotation);
            setAngularVelocity(0.0F, 0.0F, 0.0F);
            syncContactRotation();
        }
    }

    protected final void resolveBlockInterpenetration() {
        if (!level().isClientSide) {
            resolveObbBlockContacts(EntityContactBoxes.at(this).bounds().minY, Vec3.ZERO, 1);
        }
    }

    public final boolean attachToBlock(BlockPos blockPos, Vec3 hitPoint, Direction face) {
        if (level().isClientSide || isRemoved() || isPassenger()
                || !hasGlueSurface(level(), blockPos, hitPoint, face)) {
            return false;
        }
        anchorToBlock(blockPos, hitPoint, face);
        return true;
    }

    private void anchorToBlock(BlockPos blockPos, Vec3 hitPoint, Direction face) {
        entityGlue = null;
        glueBlock = blockPos.immutable();
        glueHitPoint = hitPoint;
        glueFace = face;
        enableGlue();
    }

    public final boolean attachToEntity(Entity anchor, Vec3 hitPoint) {
        if (!(level() instanceof ServerLevel server) || isRemoved() || isPassenger()
                || anchor.level() != server || !anchor.isAlive() || !anchor.isAddedToLevel()
                || !Double.isFinite(hitPoint.x) || !Double.isFinite(hitPoint.y) || !Double.isFinite(hitPoint.z)
                || dependsOn(anchor, this, server)) {
            return false;
        }
        entityGlue = new EntityGlueAnchor(anchor, hitPoint, this);
        glueBlock = null;
        glueHitPoint = null;
        glueFace = null;
        enableGlue();
        EntityGlueTickEvents.defer(server, this);
        return true;
    }

    private void enableGlue() {
        setTopSupport(null);
        glueTarget = new GluePose(position(), new Quaternionf(rotation));
        glueTargetVelocity = Vec3.ZERO;
        entityData.set(GLUED, true);
    }

    public static boolean hasGlueSurface(Level level, BlockPos blockPos, Vec3 hitPoint, Direction face) {
        if (!level.hasChunkAt(blockPos)) {
            return false;
        }
        VoxelShape shape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
        Vec3 localPoint = hitPoint.subtract(Vec3.atLowerCornerOf(blockPos));
        Vec3 offset = Vec3.atLowerCornerOf(face.getNormal()).scale(GLUE_SURFACE_TOLERANCE);
        BlockHitResult hit = shape.clip(localPoint.add(offset), localPoint.subtract(offset), BlockPos.ZERO);
        return hit != null && !hit.isInside() && hit.getDirection() == face;
    }

    public final boolean isGlued() {
        return entityData.get(GLUED);
    }

    public final void detachGlue() {
        if (level().isClientSide || !isGlued()) {
            return;
        }
        glueBlock = null;
        glueHitPoint = null;
        glueFace = null;
        entityGlue = null;
        glueTarget = null;
        glueTargetVelocity = Vec3.ZERO;
        entityData.set(GLUED, false);
    }

    protected double getMaxGlueStretch() {
        return DEFAULT_GLUE_STRETCH;
    }

    private void checkGlueStretch() {
        double maxStretch = getMaxGlueStretch();
        if (glueTarget != null && position().distanceToSqr(glueTarget.position) > maxStretch * maxStretch) {
            detachGlue();
        }
    }

    private static boolean dependsOn(Entity anchor, Entity dependent, ServerLevel server) {
        Set<UUID> visited = new HashSet<>();
        for (Entity current = anchor; current != null;) {
            if (current == dependent || !visited.add(current.getUUID())) {
                return true;
            }
            if (current.getVehicle() != null) {
                current = current.getVehicle();
            } else if (current instanceof PhysicsPropEntity prop) {
                current = prop.entityGlue != null ? server.getEntity(prop.entityGlue.anchorId) : prop.topSupport;
            } else {
                return false;
            }
        }
        return false;
    }

    private boolean dependsOnGlueAnchor(Entity other) {
        return entityGlue != null && (entityGlue.anchorId.equals(other.getUUID())
                || (level() instanceof ServerLevel server && dependsOn(server.getEntity(entityGlue.anchorId), other, server)));
    }

    public final void finishEntityGlueTick(ServerLevel server) {
        ArrayDeque<PhysicsPropEntity> chain = new ArrayDeque<>();
        Set<UUID> visited = new HashSet<>();
        long gameTime = server.getGameTime();
        PhysicsPropEntity current = this;
        while (current != null && !current.isRemoved() && current.level() == server
                && current.entityGlue != null && current.entityGlue.updatedTick != gameTime) {
            if (!visited.add(current.getUUID())) {
                current.detachGlue();
                break;
            }
            chain.push(current);
            Entity anchor = server.getEntity(current.entityGlue.anchorId);
            current = anchor instanceof PhysicsPropEntity prop ? prop : null;
        }
        while (!chain.isEmpty()) {
            chain.pop().followEntityGlue(server, gameTime);
        }
    }

    private void followEntityGlue(ServerLevel server, long gameTime) {
        EntityGlueAnchor glue = entityGlue;
        if (glue == null) {
            return;
        }
        glue.updatedTick = gameTime;
        Entity anchor = server.getEntity(glue.anchorId);
        Entity previousAnchor = glue.lastAnchor;
        if (isPassenger() || (previousAnchor != null && (previousAnchor.level() != server
                || previousAnchor.getRemovalReason() == RemovalReason.CHANGED_DIMENSION
                || (previousAnchor.getRemovalReason() != null && previousAnchor.getRemovalReason().shouldDestroy())))) {
            detachGlue();
            return;
        }
        if (anchor == null) {
            glue.lastAnchor = null;
            glueTargetVelocity = Vec3.ZERO;
            if (!server.areEntitiesLoaded(glue.lastAnchorChunk)) {
                glue.missingSince = Long.MIN_VALUE;
            } else if (glue.missingSince == Long.MIN_VALUE) {
                glue.missingSince = gameTime;
            } else if (gameTime - glue.missingSince >= 2L) {
                detachGlue();
            }
            checkGlueStretch();
            return;
        }
        if (!anchor.isAlive() || anchor.level() != server || dependsOn(anchor, this, server)) {
            detachGlue();
            return;
        }
        glue.lastAnchor = anchor;
        glue.lastAnchorChunk = anchor.chunkPosition().toLong();
        glue.missingSince = Long.MIN_VALUE;
        Quaternionf anchorRotation = EntityGlueAnchor.rotationOf(anchor);
        Vec3 anchorPivotOffset = EntityGlueAnchor.pivotOffset(anchor);
        Vec3 childPivotOffset = EntityGlueAnchor.pivotOffset(this);
        Vec3 anchorPivot = anchor.position().add(anchorPivotOffset);
        Vec3 point = anchorPivot.add(EntityGlueAnchor.transform(anchorRotation, glue.localContact));
        Vec3 childPivot = point.add(EntityGlueAnchor.transform(anchorRotation, glue.localPivotOffset));
        Vec3 destination = childPivot.subtract(childPivotOffset);
        Quaternionf nextRotation = anchorRotation.mul(glue.localRotation).normalize();
        glueTargetVelocity = previousAnchor == anchor && glueTarget != null
                ? destination.subtract(glueTarget.position) : Vec3.ZERO;
        glueTarget = new GluePose(destination, nextRotation);
        checkGlueStretch();
    }

    protected double getPhysicsGravity() {
        return 0.05;
    }

    protected double getAirDrag() {
        return 0.985;
    }

    protected double getBounceRestitution() {
        return 0.22;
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

    protected boolean skipsFreePropPhysics() {
        return false;
    }

    protected double getFloatingWaveOffset() {
        return 0.0;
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
        return false;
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

        double horizScale = getBlastHorizontalScale(power);
        double horizSpeed = (0.14 + random.nextDouble() * 0.12) * horizScale;
        double vx = dirX * horizSpeed + (random.nextDouble() - 0.5) * 0.14 * horizScale;
        double vy = getBlastVerticalSpeed(power, upwardScale);
        double vz = dirZ * horizSpeed + (random.nextDouble() - 0.5) * 0.14 * horizScale;

        Vec3 blastVelocity = new Vec3(vx, vy, vz);
        Vec3 blastImpulse = blastVelocity.subtract(getDeltaMovement());
        setDeltaMovement(blastVelocity);
        setTopSupport(null);
        setOnGround(false);
        this.hasImpulse = true;
        this.hurtMarked = true;
        setAirborne(true);

        double spinPower = Mth.clamp(power / 2.0, 0.55, 2.2);
        float angX = (float) ((dirZ * 18.0 + (random.nextDouble() - 0.5) * 26.0) * spinPower * spinScale);
        float angY = (float) (((random.nextDouble() - 0.5) * 32.0) * spinPower * spinScale);
        float angZ = (float) ((-dirX * 18.0 + (random.nextDouble() - 0.5) * 26.0) * spinPower * spinScale);
        setAngularVelocity(angX, angY, angZ);
        EntityGlueAnchor glue = entityGlue;
        PhysicsPropEntity parent = movableGlueParent(glue);
        if (glue != null && parent != null && parent.glueBlock == null) {
            Vec3 coupled = limitLength(blastImpulse.scale(0.20), MAX_GLUE_IMPULSE);
            parent.applyLinearImpulse(coupled);
            parent.addSpin(parent.glueContactTorque(glue.localContact, coupled));
        }
        syncContactRotation();
        return true;
    }

    protected double getBlastVerticalSpeed(double power, float upwardScale) {
        double base;
        if (power <= 1.5) {
            base = Mth.lerp(Mth.clamp(power / 1.5, 0.0, 1.0), 0.20, 0.24);
        } else if (power <= 3.0) {
            base = Mth.lerp((power - 1.5) / 1.5, 0.24, 0.55);
        } else if (power <= 4.0) {
            base = Mth.lerp(power - 3.0, 0.55, 1.12);
        } else {
            base = Math.min(1.20, 1.12 + (power - 4.0) * 0.04);
        }
        double jitter = (random.nextDouble() - 0.5) * 0.04;
        return Math.max(0.18, base + jitter) * upwardScale;
    }

    private static double getBlastHorizontalScale(double power) {
        if (power <= 1.5) {
            return Mth.lerp(Mth.clamp(power / 1.5, 0.0, 1.0), 0.25, 0.38);
        }
        if (power <= 3.0) {
            return Mth.lerp((power - 1.5) / 1.5, 0.38, 1.15);
        }
        if (power <= 4.0) {
            return Mth.lerp(power - 3.0, 1.15, 2.35);
        }
        return Math.min(2.8, 2.35 + (power - 4.0) * 0.2);
    }

    @Override
    public void tick() {
        super.tick();

        previousRotation.set(rotation);

        if (level().isClientSide) {
            tickClientRotation();
            if (lerpSteps > 0) {
                Vec3 prevPos = position();
                OrientedBox prevObb = supportsPropTop() ? EntityContactBoxes.at(this) : null;
                double nextX = getX() + (lerpX - getX()) / lerpSteps;
                double nextY = getY() + (lerpY - getY()) / lerpSteps;
                double nextZ = getZ() + (lerpZ - getZ()) / lerpSteps;
                lerpSteps--;
                setPos(nextX, nextY, nextZ);
                refreshContactBoundingBox();
                if (prevObb != null) {
                    Vec3 delta = position().subtract(prevPos);
                    if (delta.lengthSqr() > 1.0E-10) {
                        carryTopEntities(prevObb, delta);
                    }
                }
            } else {
                refreshContactBoundingBox();
            }
            return;
        }

        if (entityGlue != null && level() instanceof ServerLevel server) {
            EntityGlueTickEvents.defer(server, this);
        } else if (glueBlock != null && level().hasChunkAt(glueBlock)) {
            if (!hasGlueSurface(level(), glueBlock, glueHitPoint, glueFace)) {
                detachGlue();
            }
        }
        tickFreePhysics();
        if (glueBlock != null) {
            checkGlueStretch();
        }
        if (!rotation.equals(previousRotation) || hasSpin(getAngVelX(), getAngVelY(), getAngVelZ())) {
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
            clientRotationTarget.set(entityData.get(CONTACT_ROTATION));
            if (!clientRotationAnchored) {
                rotation.set(clientRotationTarget);
                previousRotation.set(clientRotationTarget);
                clientRotationAnchored = true;
                refreshContactBoundingBox();
            } else {
                correctingClientRotation = true;
            }
        }
    }

    private void tickClientRotation() {
        if (!clientRotationAnchored) {
            return;
        }
        if (!skipsFreePropPhysics() && shouldSimulatePhysics()) {
            float angX = getAngVelX();
            float angY = getAngVelY();
            float angZ = getAngVelZ();
            if (hasSpin(angX, angY, angZ)) {
                Quaternionf stepRotation = PropPoseUtil.fromDegrees(angX, angY, angZ);
                rotation.premul(stepRotation).normalize();
                if (correctingClientRotation) {
                    clientRotationTarget.premul(stepRotation).normalize();
                }
            }
        }
        if (correctingClientRotation) {
            if (Math.abs(rotation.dot(clientRotationTarget)) >= CLIENT_ROTATION_CONVERGED_DOT) {
                rotation.set(clientRotationTarget);
                correctingClientRotation = false;
            } else {
                rotation.slerp(clientRotationTarget, CLIENT_ROTATION_CORRECTION).normalize();
            }
        }
    }

    private void syncContactRotation() {
        entityData.set(CONTACT_ROTATION, new Quaternionf(rotation), true);
    }

    private static boolean hasSpin(float angX, float angY, float angZ) {
        return angX != 0.0F || angY != 0.0F || angZ != 0.0F;
    }

    private boolean respondsToPhysics() {
        return isAlive() && !isRemoved() && !isPassenger() && !skipsFreePropPhysics() && shouldSimulatePhysics();
    }

    private @Nullable PhysicsPropEntity movableGlueParent(@Nullable EntityGlueAnchor glue) {
        if (glue == null || !(level() instanceof ServerLevel server)) {
            return null;
        }
        Entity anchor = server.getEntity(glue.anchorId);
        return anchor instanceof PhysicsPropEntity prop && prop.respondsToPhysics() ? prop : null;
    }

    private Vec3 angularVelocity() {
        return new Vec3(getAngVelX(), getAngVelY(), getAngVelZ());
    }

    private void addSpin(Vec3 delta) {
        if (delta.lengthSqr() > 1.0E-8) {
            setAngularVelocity(clampAngularSpeed((float) (getAngVelX() + delta.x)),
                    clampAngularSpeed((float) (getAngVelY() + delta.y)),
                    clampAngularSpeed((float) (getAngVelZ() + delta.z)));
        }
    }

    private void applyLinearImpulse(Vec3 impulse) {
        if (impulse.lengthSqr() <= 1.0E-8) {
            return;
        }
        setDeltaMovement(getDeltaMovement().add(impulse));
        hasImpulse = true;
        hurtMarked = true;
        if (impulse.y > 0.01) {
            setTopSupport(null);
            setOnGround(false);
            setAirborne(true);
        }
    }

    private static Vec3 limitLength(Vec3 vector, double maximum) {
        double lengthSqr = vector.lengthSqr();
        return lengthSqr > maximum * maximum ? vector.scale(maximum / Math.sqrt(lengthSqr)) : vector;
    }

    private Vec3 glueContactTorque(Vec3 localContact, Vec3 impulse) {
        OrientedBox box = EntityContactBoxes.at(this);
        Vec3 point = position().add(EntityGlueAnchor.pivotOffset(this)).add(EntityGlueAnchor.transform(rotation, localContact));
        return limitLength(point.subtract(box.center()).cross(impulse).scale(Math.toDegrees(contactInverseInertia(box))),
                MAX_GLUE_SPIN_STEP);
    }

    private static float spinSpeedSqr(float angX, float angY, float angZ) {
        return angX * angX + angY * angY + angZ * angZ;
    }

    private void advanceRotation(float angX, float angY, float angZ) {
        if (hasSpin(angX, angY, angZ)) {
            rotation.premul(PropPoseUtil.fromDegrees(angX, angY, angZ)).normalize();
            refreshContactBoundingBox();
        }
    }

    private void tickFreePhysics() {
        if (skipsFreePropPhysics() || !shouldSimulatePhysics()) {
            return;
        }

        pushNearbyEntities();
        float angX = getAngVelX();
        float angY = getAngVelY();
        float angZ = getAngVelZ();
        if (topSupport != null && (isAirborne() || getDeltaMovement().lengthSqr() >= 1.0E-4 || !followTopSupport(topSupport))) {
            setTopSupport(null);
        }

        OrientedBox currentObb = EntityContactBoxes.at(this);
        double currentBottom = currentObb.bounds().minY;
        double currentFluidSurface = fluidSurface(currentBottom);
        boolean inFloatingFluid = Double.isFinite(currentFluidSurface);

        Entity support = findSupportEntity();
        boolean supported = onGround() || support != null;
        GluePose target = glueTarget;
        if (target == null && !inFloatingFluid && !isAirborne() && supported && getDeltaMovement().lengthSqr() < 1.0E-4
                && !hasSpin(angX, angY, angZ) && isInStaticEquilibrium(currentObb)) {
            if (support != topSupport) {
                setTopSupport(support);
            }
            if (hasSupportBelow()) {
                return;
            }
        }

        Vec3 prevPos = position();
        OrientedBox prevObb = currentObb;
        Vec3 prevVel = getDeltaMovement();
        double drag = getAirDrag();
        Vec3 velocity = new Vec3(prevVel.x * drag, prevVel.y, prevVel.z * drag);
        if (target != null) {
            Vec3 springForce = limitLength(target.position.subtract(position()).scale(GLUE_SPRING)
                    .add(glueTargetVelocity.subtract(prevVel).scale(GLUE_DAMPING)), MAX_GLUE_IMPULSE);
            velocity = velocity.add(springForce);
            Vec3 spin = new Vec3(angX, angY, angZ);
            PhysicsPropEntity parent = movableGlueParent(entityGlue);
            Vec3 parentSpin = parent == null ? Vec3.ZERO : parent.angularVelocity();
            Vec3 correction = limitLength(target.angularError(rotation).scale(GLUE_ANGULAR_SPRING)
                    .add(parentSpin.subtract(spin).scale(GLUE_ANGULAR_DAMPING)), MAX_GLUE_SPIN_STEP);
            if (entityGlue != null) {
                velocity = velocity.add(0.0, -getPhysicsGravity() * GLUE_GRAVITY_SCALE, 0.0);
                if (parent != null) {
                    Vec3 reaction = springForce.scale(-GLUE_REACTION_SCALE);
                    if (parent.glueBlock == null) {
                        parent.applyLinearImpulse(reaction);
                    }
                    parent.addSpin(limitLength(parent.glueContactTorque(entityGlue.localContact, reaction)
                            .subtract(correction.scale(GLUE_ANGULAR_REACTION)), MAX_GLUE_SPIN_STEP));
                }
                correction = limitLength(correction.add(glueContactTorque(entityGlue.childLocalContact, springForce)),
                        MAX_GLUE_SPIN_STEP);
            }
            angX = clampAngularSpeed((float) (angX + correction.x));
            angY = clampAngularSpeed((float) (angY + correction.y));
            angZ = clampAngularSpeed((float) (angZ + correction.z));
        } else {
            velocity = velocity.add(0.0, -getPhysicsGravity(), 0.0);
        }
        double vx = velocity.x;
        double vy = velocity.y;
        double vz = velocity.z;

        double surface = target == null
                ? Math.max(currentFluidSurface, fluidSurface(currentBottom + Math.min(0.0, vy)))
                : Double.NEGATIVE_INFINITY;
        if (Double.isFinite(surface)) {
            double targetBottom = surface + getFloatingWaveOffset();
            if (currentBottom + vy <= targetBottom || (currentBottom <= surface + 0.12 && vy <= 0.12)) {
                double floatMoveY = Mth.clamp(targetBottom - currentBottom, -0.08, 0.2);
                vx *= 0.8;
                vz *= 0.8;
                stepFloatingPhysics(vx, floatMoveY, vz, angX, angY, angZ);
                if (supportsPropTop()) {
                    Vec3 delta = position().subtract(prevPos);
                    if (delta.lengthSqr() > 1.0E-10) {
                        carryTopEntities(prevObb, delta);
                    }
                }
                return;
            }
        }

        Vec3 halfExtents = currentObb.halfExtents();
        double minHalf = Math.max(MIN_HALF_EXTENT_FLOOR,
                Math.min(halfExtents.x, Math.min(halfExtents.y, halfExtents.z)));
        double maxStepDist = minHalf * SUB_STEP_EXTENT_RATIO;
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        int steps = Mth.clamp((int) Math.ceil(speed / maxStepDist), 1, MAX_SUB_STEPS);

        double startY = getY();
        double curVx = vx;
        double curVy = vy;
        double curVz = vz;
        float curAngX = angX;
        float curAngY = angY;
        float curAngZ = angZ;
        boolean hitWall = false;
        boolean hitGround = false;
        boolean hitCeiling = false;
        boolean blockGrounded = false;
        boolean bouncedOffGround = false;
        double restitution = getBounceRestitution();

        for (int step = 0; step < steps; step++) {
            double stepPrevBottom = EntityContactBoxes.at(this).bounds().minY;
            Vec3 travel = new Vec3(curVx / steps, curVy / steps, curVz / steps);
            Vec3 clipped = EntityMovementContacts.clipHollowPropMotion(this, travel);
            if (clipped.x != travel.x || clipped.y != travel.y || clipped.z != travel.z) {
                curVx = clipped.x * steps;
                curVy = clipped.y * steps;
                curVz = clipped.z * steps;
            }
            setPos(getX() + clipped.x, getY() + clipped.y, getZ() + clipped.z);
            advanceRotation(curAngX / steps, curAngY / steps, curAngZ / steps);
            refreshContactBoundingBox();

            BlockContactSummary contacts = resolveObbBlockContacts(stepPrevBottom, new Vec3(curVx, curVy, curVz), steps);
            if (contacts.hasTorque) {
                curAngX = clampAngularSpeed(curAngX + (float) Mth.clamp(contacts.torqueX, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
                curAngY = clampAngularSpeed(curAngY + (float) Mth.clamp(contacts.torqueY, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
                curAngZ = clampAngularSpeed(curAngZ + (float) Mth.clamp(contacts.torqueZ, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
            }
            if (contacts.hasWall) {
                Vec3 vel = new Vec3(curVx, curVy, curVz);
                Vec3 wallNormal = contacts.wallNormal.normalize();
                double vn = vel.dot(wallNormal);
                if (vn < -0.04) {
                    Vec3 tangent = vel.subtract(wallNormal.scale(vn)).scale(getTangentDamping());
                    Vec3 reflected = tangent.subtract(wallNormal.scale(vn * restitution));
                    curVx = reflected.x;
                    curVy = reflected.y;
                    curVz = reflected.z;
                    curAngX *= 0.72F;
                    curAngY *= 0.72F;
                    curAngZ *= 0.72F;
                    hitWall = true;
                } else if (vn < 0.0) {
                    Vec3 slid = vel.subtract(wallNormal.scale(vn));
                    curVx = slid.x;
                    curVy = slid.y;
                    curVz = slid.z;
                }
            }

            if (contacts.hasCeiling && curVy > 0.0) {
                if (curVy > 0.04) {
                    curVy = -curVy * restitution;
                    curAngX *= 0.72F;
                    curAngY *= 0.72F;
                    curAngZ *= 0.72F;
                    hitWall = true;
                } else {
                    curVy = 0.0;
                }
                hitCeiling = true;
            }

            if (contacts.hasGround) {
                blockGrounded = true;
                if (curVy < 0.0) {
                    double impactSpeedY = Math.abs(prevVel.y);
                    double friction = getGroundFriction();
                    if (impactSpeedY > SETTLE_SPEED_Y) {
                        double bounceY = impactSpeedY * restitution;
                        if (bounceY > 0.04) {
                            curVx *= friction;
                            curVz *= friction;
                            curVy = bounceY;
                            curAngX *= 0.55F;
                            curAngY *= 0.55F;
                            curAngZ *= 0.55F;
                            hitGround = true;
                            bouncedOffGround = true;
                            blockGrounded = false;
                            break;
                        }
                        curVx *= friction;
                        curVz *= friction;
                        curVy = 0.0;
                        hitGround = true;
                        break;
                    }
                    if (impactSpeedY > GROUND_IMPACT_SPEED_Y) {
                        hitGround = true;
                    }
                    curVx *= friction;
                    curVz *= friction;
                    curVy = 0.0;
                    break;
                }
            }
        }

        boolean entityGrounded = false;
        if (!blockGrounded && !bouncedOffGround && curVy <= 0.0) {
            Entity landingSupport = landOnEntity(startY);
            entityGrounded = landingSupport != null;
            if (landingSupport != null) {
                double impactSpeedY = Math.max(0.0, landingSupport.getDeltaMovement().y - curVy);
                Vec3 entityTorque = computeContactTorqueDeg(EntityContactBoxes.at(this), new Vec3(0.0, 1.0, 0.0),
                        (target == null ? getPhysicsGravity() : 0.0) + impactSpeedY * IMPACT_IMPULSE_FACTOR);
                curAngX = clampAngularSpeed(curAngX + (float) Mth.clamp(entityTorque.x, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
                curAngY = clampAngularSpeed(curAngY + (float) Mth.clamp(entityTorque.y, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
                curAngZ = clampAngularSpeed(curAngZ + (float) Mth.clamp(entityTorque.z, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
                double friction = getGroundFriction();
                if (impactSpeedY > SETTLE_SPEED_Y) {
                    double bounceY = impactSpeedY * (landingSupport instanceof PhysicsPropEntity ? PROP_RESTITUTION : restitution);
                    if (bounceY > 0.04) {
                        setTopSupport(null);
                        curVx *= friction;
                        curVz *= friction;
                        curVy = bounceY;
                        curAngX *= 0.55F;
                        curAngY *= 0.55F;
                        curAngZ *= 0.55F;
                        hitGround = true;
                        bouncedOffGround = true;
                        entityGrounded = false;
                    } else {
                        curVx *= friction;
                        curVz *= friction;
                        curVy = 0.0;
                        hitGround = true;
                    }
                } else {
                    if (impactSpeedY > GROUND_IMPACT_SPEED_Y) {
                        hitGround = true;
                    }
                    curVx *= friction;
                    curVz *= friction;
                    curVy = 0.0;
                }
            }
        }

        boolean groundedNow = (blockGrounded || entityGrounded) && !bouncedOffGround;
        if (blockGrounded) {
            setTopSupport(null);
        }

        this.horizontalCollision = hitWall;
        this.verticalCollision = blockGrounded || hitCeiling;
        this.setOnGround(groundedNow);

        if (groundedNow) {
            boolean stoppedHoriz = curVx * curVx + curVz * curVz < SETTLE_SPEED_HORIZ_SQR;
            if (stoppedHoriz) {
                curVx = 0.0;
                curVz = 0.0;
            }
            float angularDrag = stoppedHoriz ? 0.50F : 0.65F;
            curAngX *= angularDrag;
            curAngY *= angularDrag;
            curAngZ *= angularDrag;

            if (stoppedHoriz && spinSpeedSqr(curAngX, curAngY, curAngZ) < SLEEP_SPIN_SQR
                    && isInStaticEquilibrium(EntityContactBoxes.at(this))) {
                curAngX = 0.0F;
                curAngY = 0.0F;
                curAngZ = 0.0F;
                setAirborne(false);
            }
        }

        setDeltaMovement(curVx, curVy, curVz);
        setAngularVelocity(curAngX, curAngY, curAngZ);

        if (supportsPropTop()) {
            Vec3 delta = position().subtract(prevPos);
            if (delta.lengthSqr() > 1.0E-10) {
                carryTopEntities(prevObb, delta);
            }
        }

        if (hitGround || hitWall) {
            syncContactRotation();
            this.hurtMarked = true;
            onPhysicsImpact(prevVel, getDeltaMovement(), hitGround, hitWall);
        }
    }

    private void stepFloatingPhysics(double vx, double moveY, double vz, float angX, float angY, float angZ) {
        double prevBottom = EntityContactBoxes.at(this).bounds().minY;
        Vec3 travel = EntityMovementContacts.clipHollowPropMotion(this, new Vec3(vx, moveY, vz));
        vx = travel.x;
        moveY = travel.y;
        vz = travel.z;
        setPos(getX() + vx, getY() + moveY, getZ() + vz);
        if (hasSpin(angX, angY, angZ)) {
            advanceRotation(angX * 0.5F, angY * 0.5F, angZ * 0.5F);
        }
        refreshContactBoundingBox();
        BlockContactSummary contacts = resolveObbBlockContacts(prevBottom, new Vec3(vx, moveY, vz), 1);

        double nextVx = Math.abs(vx) < 1.0E-4 ? 0.0 : vx;
        double nextVz = Math.abs(vz) < 1.0E-4 ? 0.0 : vz;
        float nextAngX = angX;
        float nextAngY = angY;
        float nextAngZ = angZ;
        if (contacts.hasTorque) {
            nextAngX = clampAngularSpeed(nextAngX + (float) Mth.clamp(contacts.torqueX, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
            nextAngY = clampAngularSpeed(nextAngY + (float) Mth.clamp(contacts.torqueY, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
            nextAngZ = clampAngularSpeed(nextAngZ + (float) Mth.clamp(contacts.torqueZ, -MAX_CONTACT_TORQUE_DEG, MAX_CONTACT_TORQUE_DEG));
        }
        nextAngX = Math.abs(nextAngX) < 0.25F ? 0.0F : nextAngX * 0.65F;
        nextAngY = Math.abs(nextAngY) < 0.25F ? 0.0F : nextAngY * 0.65F;
        nextAngZ = Math.abs(nextAngZ) < 0.25F ? 0.0F : nextAngZ * 0.65F;
        setAirborne(false);
        setOnGround(false);
        setTopSupport(null);
        setDeltaMovement(nextVx, 0.0, nextVz);
        setAngularVelocity(nextAngX, nextAngY, nextAngZ);
    }

    private static boolean isInStaticEquilibrium(OrientedBox obb) {
        Vec3 contact = obb.deepestContactPoint(new Vec3(0.0, 1.0, 0.0));
        Vec3 lever = contact.subtract(obb.center());
        return lever.x * lever.x + lever.z * lever.z <= STATIC_EQUILIBRIUM_LEVER_SQR;
    }

    private Vec3 computeContactTorqueDeg(OrientedBox obb, Vec3 normal, double normalImpulse) {
        if (normalImpulse <= 1.0E-6) {
            return Vec3.ZERO;
        }
        Vec3 contactPoint = obb.deepestContactPoint(normal);
        Vec3 lever = contactPoint.subtract(obb.center());
        Vec3 torque = lever.cross(normal.scale(normalImpulse));
        Vec3 half = obb.halfExtents();
        double inertia = Math.max(0.02, (half.x * half.x + half.y * half.y + half.z * half.z) / 3.0);
        double scale = Math.toDegrees(CONTACT_TORQUE_SCALE / inertia);
        return torque.scale(scale);
    }

    private static float clampAngularSpeed(float value) {
        return Mth.clamp(value, -MAX_ANGULAR_SPEED_DEG, MAX_ANGULAR_SPEED_DEG);
    }

    private BlockContactSummary resolveObbBlockContacts(double prevBottomY, Vec3 velocity, int steps) {
        BlockContactSummary summary = new BlockContactSummary();
        CollisionContext context = CollisionContext.of(this);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Vec3 groundNormal = Vec3.ZERO;

        for (int iter = 0; iter < MAX_BLOCK_SOLVE_ITERATIONS; iter++) {
            OrientedBox obb = EntityContactBoxes.at(this);
            AABB query = obb.bounds();
            int minX = Mth.floor(query.minX);
            int maxX = Mth.floor(query.maxX);
            int minY = Mth.floor(query.minY);
            int maxY = Mth.floor(query.maxY);
            int minZ = Mth.floor(query.minZ);
            int maxZ = Mth.floor(query.maxZ);

            boolean movedThisIter = false;
            for (int bx = minX; bx <= maxX; bx++) {
                for (int by = minY; by <= maxY; by++) {
                    for (int bz = minZ; bz <= maxZ; bz++) {
                        cursor.set(bx, by, bz);
                        if (!level().hasChunkAt(cursor)) {
                            continue;
                        }
                        BlockState state = level().getBlockState(cursor);
                        if (state.isAir()) {
                            continue;
                        }
                        VoxelShape shape = state.getCollisionShape(level(), cursor, context);
                        if (shape.isEmpty()) {
                            continue;
                        }
                        for (AABB localAabb : shape.toAabbs()) {
                            AABB worldAabb = localAabb.move(bx, by, bz);
                            if (!query.intersects(worldAabb)) {
                                continue;
                            }
                            Vec3 mtv = obb.minimumTranslationVector(OrientedBox.fromAabb(worldAabb));
                            if (mtv == null) {
                                continue;
                            }
                            if (mtv.y < -1.0E-5 && prevBottomY >= worldAabb.maxY - BLOCK_TOP_GUARD_MARGIN) {
                                double liftY = Math.max(worldAabb.maxY - obb.bounds().minY + BLOCK_MTV_SKIN, BLOCK_MTV_SKIN);
                                mtv = new Vec3(0.0, liftY, 0.0);
                            }

                            setPos(getX() + mtv.x, getY() + mtv.y, getZ() + mtv.z);
                            refreshContactBoundingBox();
                            obb = EntityContactBoxes.at(this);
                            query = obb.bounds();
                            movedThisIter = true;

                            Vec3 normal = mtv.normalize();
                            if (normal.y > UPWARD_NORMAL_RATIO) {
                                summary.hasGround = true;
                                if (normal.y > groundNormal.y) {
                                    groundNormal = normal;
                                }
                            } else {
                                if (iter == 0) {
                                    double impactImpulse = Math.max(0.0, -velocity.dot(normal)) * IMPACT_IMPULSE_FACTOR;
                                    summary.addTorque(computeContactTorqueDeg(obb, normal, impactImpulse));
                                }
                                if (normal.y < -UPWARD_NORMAL_RATIO) {
                                    summary.hasCeiling = true;
                                } else {
                                    summary.hasWall = true;
                                    summary.wallNormal = summary.wallNormal.add(normal);
                                }
                            }
                        }
                    }
                }
            }
            if (!movedThisIter) {
                break;
            }
        }
        if (summary.hasGround) {
            double gravityAlongNormal = getPhysicsGravity() * groundNormal.y;
            double supportImpulse = gravityAlongNormal / steps;
            double impactImpulse = Math.max(0.0, -velocity.dot(groundNormal) - gravityAlongNormal) * IMPACT_IMPULSE_FACTOR;
            summary.addTorque(computeContactTorqueDeg(EntityContactBoxes.at(this), groundNormal, supportImpulse + impactImpulse));
        }
        return summary;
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
        if (topSupport == entity || (entity != null && (isGlued() || !canStandOn(entity)))) {
            return;
        }
        topSupport = entity;
        lastSupportPosition = entity == null ? Vec3.ZERO : entity.position();
        entityData.set(CONTACT_SUPPORT, entity == null ? Optional.empty() : Optional.of(entity.getUUID()));
    }

    public final boolean followTopSupport(Entity support) {
        if (topSupport != support || !canStandOn(support)
                || getDeltaMovement().lengthSqr() >= 1.0E-4) {
            return false;
        }
        Vec3 delta = support.position().subtract(lastSupportPosition);
        OrientedBox ownShape = EntityContactBoxes.at(this);
        OrientedBox supportShape = EntityContactBoxes.at(support);
        AABB own = ownShape.bounds();
        AABB surface = supportShape.bounds();
        AABB previous = surface.move(delta.scale(-1.0));
        if (support instanceof PhysicsPropEntity || ownShape.isHollow() || supportShape.isHollow()) {
            OrientedBox previousSupport = supportShape.move(delta.scale(-1.0));
            Vec3 rise = new Vec3(0.0, SUPPORT_REACH, 0.0);
            if (!Double.isFinite(supportFraction(ownShape.move(rise), previousSupport, rise.scale(-2.0), rise.y))) {
                return false;
            }
        } else if (Math.abs(own.minY - previous.maxY) > SUPPORT_REACH
                || !overlapsFootprint(own, previous) || !overlapsFootprint(own, surface)) {
            return false;
        }
        if (delta.lengthSqr() > 1.0E-10) {
            Vec3 origin = position();
            Vec3 destination = origin.add(delta);
            if (!level().hasChunkAt(BlockPos.containing(destination))) {
                return false;
            }
            lastSupportPosition = support.position();
            move(MoverType.SELF, delta);
            Vec3 actualMovement = position().subtract(origin);
            if (supportsPropTop() && actualMovement.lengthSqr() > 1.0E-10) {
                carryTopEntities(ownShape, actualMovement);
            }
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
        return entity != this && entity.level() == level() && entity.isAlive()
                && !isPassengerOfSameVehicle(entity) && (entity instanceof PrimedTnt
                || (entity instanceof PhysicsPropEntity prop ? prop.supportsPropTop() : entity.canBeCollidedWith()))
                && (!(entity instanceof PhysicsPropEntity prop)
                        || !(level() instanceof ServerLevel server) || !dependsOn(prop, this, server));
    }

    private static boolean overlapsFootprint(AABB first, AABB second) {
        return first.maxX > second.minX && first.minX < second.maxX
                && first.maxZ > second.minZ && first.minZ < second.maxZ;
    }

    private void carryTopEntities(OrientedBox prevObb, Vec3 delta) {
        if (level().isClientSide && isGlued()) {
            return;
        }
        AABB prevBounds = prevObb.bounds();
        AABB search = prevBounds.inflate(0.15, 0.25, 0.15);
        List<Entity> candidates = level().getEntities(this, search,
                entity -> !(entity instanceof PhysicsPropEntity) && !hasTopSupport(entity)
                        && entity.isAlive() && !entity.isSpectator() && !entity.isPassenger()
                        && !isPassengerOfSameVehicle(entity));
        for (Entity rider : candidates) {
            AABB riderBox = rider.getBoundingBox();
            if (riderBox.minY < prevBounds.minY) {
                continue;
            }
            OrientedBox probe = OrientedBox.fromAabb(riderBox.move(0.0, -CARRY_PROBE_DEPTH, 0.0));
            Vec3 mtv = probe.minimumTranslationVector(prevObb);
            if (mtv != null && mtv.y > UPWARD_NORMAL_RATIO * mtv.length() && !dependsOnGlueAnchor(rider)) {
                rider.move(MoverType.SELF, delta);
                if (delta.y < 0.0) {
                    rider.resetFallDistance();
                }
            }
        }
    }

    private void pushNearbyEntities() {
        if (glueBlock != null || isPassenger() || !participatesInObbContact()) {
            return;
        }
        List<Entity> nearby = level().getEntities(this, getBoundingBox().inflate(EntityContactBoxes.BROAD_PHASE_MARGIN),
                entity -> entity.isAlive() && !entity.isSpectator() && !isPassengerOfSameVehicle(entity));
        for (Entity other : nearby) {
            PhysicsPropEntity prop = other instanceof PhysicsPropEntity otherProp ? otherProp : null;
            boolean movable = prop != null && prop.glueBlock == null && prop.respondsToPhysics();
            if (hasTopSupport(other) || (prop != null && (prop.hasTopSupport(this) || !prop.participatesInObbContact()))
                    || (movable && getId() > other.getId())) {
                continue;
            }
            OrientedBox contactBox = EntityContactBoxes.at(this);
            OrientedBox otherContact = EntityContactBoxes.at(other);
            if (!contactBox.bounds().intersects(otherContact.bounds())) {
                continue;
            }
            Vec3 mtv = contactBox.minimumTranslationVector(otherContact);
            if (mtv == null || mtv.lengthSqr() < 1.0E-14 || dependsOnGlueAnchor(other)
                    || (prop != null && prop.dependsOnGlueAnchor(this))) {
                continue;
            }
            Vec3 normal = mtv.normalize();
            boolean sideContact = Math.abs(normal.y) <= UPWARD_NORMAL_RATIO;
            if (prop == null && !sideContact) {
                continue;
            }
            if (prop != null && sideContact) {
                onPropContact(prop, getDeltaMovement());
                if (movable && !isRemoved() && !prop.isRemoved()) {
                    prop.onPropContact(this, prop.getDeltaMovement());
                }
                if (!respondsToPhysics() || glueBlock != null) {
                    return;
                }
                if (!prop.isAlive() || dependsOnGlueAnchor(prop) || prop.dependsOnGlueAnchor(this)) {
                    continue;
                }
                movable = prop.glueBlock == null && prop.respondsToPhysics();
            }
            Vec3 separation = limitLength(mtv, MAX_CONTACT_SEPARATION).scale(movable ? 0.5 : 1.0);
            separateContact(separation, contactBox);
            if (movable) {
                prop.separateContact(separation.scale(-1.0), otherContact);
            }
            resolveContactImpulse(other, movable ? prop : null, contactBox, otherContact, normal);
        }
    }

    private void separateContact(Vec3 separation, OrientedBox box) {
        setPos(position().add(separation));
        refreshContactBoundingBox();
        resolveObbBlockContacts(box.bounds().minY, Vec3.ZERO, 1);
    }

    private static double contactInverseInertia(OrientedBox box) {
        return 0.25 / Math.max(0.02, box.halfExtents().lengthSqr() / 3.0);
    }

    private void resolveContactImpulse(Entity other, @Nullable PhysicsPropEntity movable, OrientedBox box,
            OrientedBox otherBox, Vec3 normal) {
        Vec3 point = box.deepestContactPoint(normal).lerp(otherBox.deepestContactPoint(normal.scale(-1.0)), 0.5);
        Vec3 lever = point.subtract(box.center());
        Vec3 otherLever = point.subtract(otherBox.center());
        Vec3 relative = getDeltaMovement().subtract(other.getDeltaMovement())
                .add(angularVelocity().scale(Math.PI / 180.0).cross(lever));
        double inverseInertia = contactInverseInertia(box);
        double otherInverseInertia = 0.0;
        double inverseMass = 1.0;
        if (movable != null) {
            relative = relative.subtract(movable.angularVelocity().scale(Math.PI / 180.0).cross(otherLever));
            otherInverseInertia = contactInverseInertia(otherBox);
            inverseMass += 1.0;
        }
        double closing = relative.dot(normal);
        if (closing >= 0.0) {
            return;
        }
        double normalMass = inverseMass + lever.cross(normal).lengthSqr() * inverseInertia
                + otherLever.cross(normal).lengthSqr() * otherInverseInertia;
        double restitution = -closing > GROUND_IMPACT_SPEED_Y ? PROP_RESTITUTION : 0.0;
        double magnitude = -(1.0 + restitution) * closing / normalMass;
        Vec3 tangent = relative.subtract(normal.scale(closing));
        Vec3 tangentDirection = tangent.normalize();
        double tangentMass = inverseMass + lever.cross(tangentDirection).lengthSqr() * inverseInertia
                + otherLever.cross(tangentDirection).lengthSqr() * otherInverseInertia;
        Vec3 impulse = normal.scale(magnitude).subtract(limitLength(tangent.scale(1.0 / tangentMass),
                magnitude * PROP_CONTACT_FRICTION));
        applyLinearImpulse(impulse);
        addSpin(limitLength(lever.cross(impulse).scale(Math.toDegrees(inverseInertia)), MAX_CONTACT_TORQUE_DEG));
        if (movable != null) {
            Vec3 opposite = impulse.scale(-1.0);
            movable.applyLinearImpulse(opposite);
            movable.addSpin(limitLength(otherLever.cross(opposite).scale(Math.toDegrees(otherInverseInertia)),
                    MAX_CONTACT_TORQUE_DEG));
        }
    }

    @Nullable
    protected Entity findSupportEntity() {
        SurfaceContact support = findSurfaceContact(SUPPORT_STEP, 0.0);
        return support == null ? null : support.entity;
    }

    @Nullable
    private SurfaceContact findSurfaceContact(double raise, double descent) {
        OrientedBox start = EntityContactBoxes.atOffset(this, new Vec3(0.0, raise, 0.0));
        Vec3 down = new Vec3(0.0, -raise - SUPPORT_REACH, 0.0);
        AABB query = start.bounds().expandTowards(down).inflate(EntityContactBoxes.BROAD_PHASE_MARGIN);
        List<Entity> candidates = level().getEntities(this, query, this::canStandOn);
        SurfaceContact nearest = null;
        for (Entity candidate : candidates) {
            OrientedBox target = EntityContactBoxes.at(candidate);
            double hit = candidate instanceof PhysicsPropEntity || start.isHollow() || target.isHollow()
                    ? supportFraction(start, target, down, raise - descent)
                    : start.sweep(target, down);
            if (hit > 0.0 && hit <= 1.0) {
                double lift = raise + down.y * hit;
                if (nearest == null || lift > nearest.lift || (lift == nearest.lift && candidate == topSupport)) {
                    nearest = new SurfaceContact(candidate, lift);
                }
            }
        }
        return nearest;
    }

    private static double supportFraction(OrientedBox moving, OrientedBox support, Vec3 down, double referenceDrop) {
        double earliest = Double.POSITIVE_INFINITY;
        for (OrientedBox part : moving.parts()) {
            for (OrientedBox surface : support.parts()) {
                if (part.center().y - referenceDrop <= surface.center().y) {
                    continue;
                }
                double hit = part.sweep(surface, down);
                if (hit <= 0.0 || hit > 1.0 || hit >= earliest) {
                    continue;
                }
                Vec3 normal = part.move(down.scale(hit).add(0.0, -BLOCK_MTV_SKIN, 0.0)).minimumTranslationVector(surface);
                if (normal != null && normal.y > UPWARD_NORMAL_RATIO * normal.length()) {
                    earliest = hit;
                }
            }
        }
        return earliest;
    }

    private @Nullable Entity landOnEntity(double startY) {
        double descent = Math.max(0.0, startY - getY());
        SurfaceContact contact = findSurfaceContact(Math.max(SUPPORT_STEP, descent + SUPPORT_REACH), descent);
        if (contact == null) {
            return null;
        }

        for (OrientedBox part : EntityContactBoxes.at(this).parts()) {
            AABB path = part.bounds().expandTowards(0.0, contact.lift, 0.0);
            if (level().getBlockCollisions(this, path).iterator().hasNext()) {
                return null;
            }
        }

        setPos(getX(), getY() + contact.lift, getZ());
        refreshContactBoundingBox();
        setTopSupport(contact.entity);
        return contact.entity;
    }

    protected boolean hasSupportBelow() {
        return hasBlockSupport() || findSupportEntity() != null;
    }

    private boolean hasBlockSupport() {
        OrientedBox probe = EntityContactBoxes.atOffset(this, new Vec3(0.0, -0.05, 0.0));
        AABB query = probe.bounds();
        CollisionContext context = CollisionContext.of(this);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minX = Mth.floor(query.minX);
        int maxX = Mth.floor(query.maxX);
        int minY = Mth.floor(query.minY);
        int maxY = Mth.floor(query.maxY);
        int minZ = Mth.floor(query.minZ);
        int maxZ = Mth.floor(query.maxZ);
        for (int bx = minX; bx <= maxX; bx++) {
            for (int by = minY; by <= maxY; by++) {
                for (int bz = minZ; bz <= maxZ; bz++) {
                    cursor.set(bx, by, bz);
                    if (!level().hasChunkAt(cursor)) {
                        continue;
                    }
                    BlockState state = level().getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }
                    VoxelShape shape = state.getCollisionShape(level(), cursor, context);
                    if (shape.isEmpty()) {
                        continue;
                    }
                    for (AABB localAabb : shape.toAabbs()) {
                        AABB worldAabb = localAabb.move(bx, by, bz);
                        if (query.intersects(worldAabb) && probe.intersects(OrientedBox.fromAabb(worldAabb))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static final class BlockContactSummary {
        private boolean hasGround;
        private boolean hasCeiling;
        private boolean hasWall;
        private boolean hasTorque;
        private double torqueX;
        private double torqueY;
        private double torqueZ;
        private Vec3 wallNormal = Vec3.ZERO;

        private void addTorque(Vec3 torque) {
            if (torque.lengthSqr() > 1.0E-8) {
                torqueX += torque.x;
                torqueY += torque.y;
                torqueZ += torque.z;
                hasTorque = true;
            }
        }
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
        CompoundTag savedEntityGlue = tag.getCompound(ENTITY_GLUE_TAG);
        if (savedEntityGlue.hasUUID("Anchor")) {
            entityGlue = new EntityGlueAnchor(savedEntityGlue);
            enableGlue();
        } else if (tag.contains(BLOCK_GLUE_TAG, Tag.TAG_COMPOUND)) {
            CompoundTag glue = tag.getCompound(BLOCK_GLUE_TAG);
            anchorToBlock(BlockPos.of(glue.getLong("Block")),
                    new Vec3(glue.getDouble("X"), glue.getDouble("Y"), glue.getDouble("Z")),
                    Direction.from3DDataValue(glue.getByte("Face")));
            if (glue.contains("RestOffset", Tag.TAG_COMPOUND) && glue.contains("RestRotation", Tag.TAG_COMPOUND)) {
                glueTarget = new GluePose(glueHitPoint.add(EntityGlueAnchor.readVector(glue.getCompound("RestOffset"))),
                        GluePose.readRotation(glue.getCompound("RestRotation")));
            }
        }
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
        if (entityGlue != null) {
            tag.put(ENTITY_GLUE_TAG, entityGlue.save());
        } else if (glueBlock != null) {
            CompoundTag glue = new CompoundTag();
            glue.putLong("Block", glueBlock.asLong());
            glue.putDouble("X", glueHitPoint.x);
            glue.putDouble("Y", glueHitPoint.y);
            glue.putDouble("Z", glueHitPoint.z);
            glue.putByte("Face", (byte) glueFace.get3DDataValue());
            if (glueTarget != null) {
                glue.put("RestOffset", EntityGlueAnchor.saveVector(glueTarget.position.subtract(glueHitPoint)));
                glue.put("RestRotation", GluePose.saveRotation(glueTarget.rotation));
            }
            tag.put(BLOCK_GLUE_TAG, glue);
        }
    }

    private static final class GluePose {
        private final Vec3 position;
        private final Quaternionf rotation;

        private GluePose(Vec3 position, Quaternionf rotation) {
            this.position = position;
            this.rotation = rotation;
        }

        private Vec3 angularError(Quaternionf current) {
            Quaternionf error = new Quaternionf(current).conjugate().premul(rotation).normalize();
            Vec3 axis = new Vec3(error.x, error.y, error.z);
            double length = axis.length();
            if (length < 1.0E-6) {
                return Vec3.ZERO;
            }
            double angle = Math.toDegrees(2.0 * Math.atan2(length, Math.abs(error.w)));
            return axis.scale(Math.copySign(angle / length, error.w));
        }

        private static Quaternionf readRotation(CompoundTag pose) {
            return new Quaternionf(pose.getFloat("X"), pose.getFloat("Y"), pose.getFloat("Z"), pose.getFloat("W"));
        }

        private static CompoundTag saveRotation(Quaternionf rotation) {
            CompoundTag pose = new CompoundTag();
            pose.putFloat("X", rotation.x);
            pose.putFloat("Y", rotation.y);
            pose.putFloat("Z", rotation.z);
            pose.putFloat("W", rotation.w);
            return pose;
        }
    }

    private static final class EntityGlueAnchor {
        private final UUID anchorId;
        private final Vec3 localContact;
        private final Vec3 localPivotOffset;
        private final Quaternionf localRotation;
        private final Vec3 childLocalContact;
        private @Nullable Entity lastAnchor;
        private long lastAnchorChunk;
        private long missingSince = Long.MIN_VALUE;
        private long updatedTick = Long.MIN_VALUE;

        private EntityGlueAnchor(Entity anchor, Vec3 point, PhysicsPropEntity prop) {
            anchorId = anchor.getUUID();
            lastAnchor = anchor;
            lastAnchorChunk = anchor.chunkPosition().toLong();
            Quaternionf inverse = rotationOf(anchor).conjugate();
            Vec3 anchorPivot = anchor.position().add(pivotOffset(anchor));
            Vec3 childPivot = prop.position().add(pivotOffset(prop));
            localContact = transform(inverse, point.subtract(anchorPivot));
            localPivotOffset = transform(inverse, childPivot.subtract(point));
            localRotation = inverse.mul(prop.rotation).normalize();
            childLocalContact = transform(new Quaternionf(prop.rotation).conjugate(), point.subtract(childPivot));
        }

        private EntityGlueAnchor(CompoundTag tag) {
            anchorId = tag.getUUID("Anchor");
            lastAnchorChunk = tag.getLong("Chunk");
            localContact = readVector(tag.getCompound("PivotContact"));
            localPivotOffset = readVector(tag.getCompound("PivotOffset"));
            localRotation = GluePose.readRotation(tag.getCompound("Rotation"));
            childLocalContact = transform(new Quaternionf(localRotation).conjugate(), localPivotOffset.scale(-1.0));
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Anchor", anchorId);
            tag.putLong("Chunk", lastAnchorChunk);
            tag.put("PivotContact", saveVector(localContact));
            tag.put("PivotOffset", saveVector(localPivotOffset));
            tag.put("Rotation", GluePose.saveRotation(localRotation));
            return tag;
        }

        private static Vec3 pivotOffset(Entity entity) {
            return entity instanceof PhysicsPropEntity prop
                    ? new Vec3(0.0, EntityContactBoxes.pivotY(prop), 0.0) : Vec3.ZERO;
        }

        private static Quaternionf rotationOf(Entity anchor) {
            if (anchor instanceof PhysicsPropEntity prop) {
                return new Quaternionf(prop.rotation);
            }
            return PropPoseUtil.fromDegrees(anchor.getXRot(), -anchor.getYRot(), 0.0F);
        }

        private static Vec3 transform(Quaternionf rotation, Vec3 vector) {
            Vector3f transformed = rotation.transform(vector.toVector3f());
            return new Vec3(transformed.x, transformed.y, transformed.z);
        }

        private static Vec3 readVector(CompoundTag tag) {
            return new Vec3(tag.getDouble("X"), tag.getDouble("Y"), tag.getDouble("Z"));
        }

        private static CompoundTag saveVector(Vec3 vector) {
            CompoundTag tag = new CompoundTag();
            tag.putDouble("X", vector.x);
            tag.putDouble("Y", vector.y);
            tag.putDouble("Z", vector.z);
            return tag;
        }
    }
}
