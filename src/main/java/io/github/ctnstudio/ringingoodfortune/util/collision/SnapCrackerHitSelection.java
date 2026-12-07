package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.events.EntityMotionEvents;
import java.util.LinkedHashSet;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3d;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class SnapCrackerHitSelection {
    private SnapCrackerHitSelection() {
    }

    public static HitResult find(Entity projectile, Predicate<Entity> filter) {
        Level level = projectile.level();
        Vec3 start = projectile.position();
        Vec3 movement = projectile.getDeltaMovement();
        HitResult block = level.clip(new ClipContext(start, start.add(movement),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
        double movementSquared = movement.lengthSqr();
        double nearestFraction = block.getType() == HitResult.Type.MISS
                ? Double.POSITIVE_INFINITY
                : movementSquared == 0.0 ? 0.0 : block.getLocation().subtract(start).dot(movement) / movementSquared;
        Vec3 previousPosition = new Vec3(projectile.xo, projectile.yo, projectile.zo);
        OrientedBox projectileStart = translate(EntityContactBoxes.previous(projectile), start.subtract(previousPosition));
        OrientedBox projectileEnd = EntityContactBoxes.atOffset(projectile, movement);
        AABB projectilePath = sweptBounds(projectileStart, projectileEnd);
        var candidates = new LinkedHashSet<>(level.getEntities(projectile,
                projectilePath.inflate(EntityContactBoxes.BROAD_PHASE_MARGIN), entity -> true));
        if (level instanceof ServerLevel server) {
            candidates.addAll(EntityMotionEvents.movingThrough(server, projectilePath));
        }
        EntityHitResult nearest = null;
        for (Entity target : candidates) {
            if (target == projectile || target.isRemoved() || !filter.test(target)) {
                continue;
            }
            OrientedBox targetEnd = EntityContactBoxes.at(target);
            OrientedBox sampledStart = level instanceof ServerLevel server
                    ? EntityMotionEvents.startBox(server, target, targetEnd) : null;
            OrientedBox targetStart = sampledStart == null ? targetEnd : sampledStart;
            if (!projectilePath.intersects(sweptBounds(targetStart, targetEnd))) {
                continue;
            }
            double fraction = projectileStart.sweep(projectileEnd, targetStart, targetEnd);
            if (fraction < nearestFraction) {
                nearestFraction = fraction;
                Vec3 projectilePosition = start.add(movement.scale(fraction));
                Vec3 projectileCenter = projectileStart.center().lerp(projectileEnd.center(), fraction);
                nearest = new SurfaceHit(target, projectilePosition,
                        surfacePoint(targetStart, targetEnd, projectileCenter, fraction));
            }
        }
        return nearest == null ? block : nearest;
    }

    private static Vec3 surfacePoint(OrientedBox start, OrientedBox end, Vec3 point, double fraction) {
        if (start.isHollow() && end.isHollow()) {
            var startParts = start.parts();
            var endParts = end.parts();
            Vec3 nearest = point;
            double nearestDistance = Double.POSITIVE_INFINITY;
            for (int index = 0; index < startParts.size(); index++) {
                Vec3 candidate = surfacePoint(startParts.get(index), endParts.get(index), point, fraction);
                double distance = candidate.distanceToSqr(point);
                if (distance < nearestDistance) {
                    nearest = candidate;
                    nearestDistance = distance;
                }
            }
            return nearest;
        }
        Vec3 center = start.center().lerp(end.center(), fraction);
        Quaterniond basis = rotation(start).slerp(rotation(end), fraction);
        Vec3 offset = point.subtract(center);
        Vector3d local = basis.transformInverse(new Vector3d(offset.x, offset.y, offset.z));
        Vec3 half = start.halfExtents();
        if (Math.abs(local.x) <= half.x && Math.abs(local.y) <= half.y && Math.abs(local.z) <= half.z) {
            double xDepth = half.x - Math.abs(local.x);
            double yDepth = half.y - Math.abs(local.y);
            double zDepth = half.z - Math.abs(local.z);
            if (xDepth <= yDepth && xDepth <= zDepth) {
                local.x = Math.copySign(half.x, local.x);
            } else if (yDepth <= zDepth) {
                local.y = Math.copySign(half.y, local.y);
            } else {
                local.z = Math.copySign(half.z, local.z);
            }
        } else {
            local.set(Mth.clamp(local.x, -half.x, half.x), Mth.clamp(local.y, -half.y, half.y),
                    Mth.clamp(local.z, -half.z, half.z));
        }
        basis.transform(local);
        return center.add(local.x, local.y, local.z);
    }

    private static Quaterniond rotation(OrientedBox box) {
        Vec3 xAxis = box.axisX();
        Vec3 yAxis = box.axisY();
        Vec3 zAxis = xAxis.cross(yAxis);
        return new Quaterniond().setFromNormalized(new Matrix3d(
                xAxis.x, xAxis.y, xAxis.z, yAxis.x, yAxis.y, yAxis.z, zAxis.x, zAxis.y, zAxis.z)).normalize();
    }

    public static final class SurfaceHit extends EntityHitResult {
        private final Vec3 surfacePosition;

        private SurfaceHit(Entity target, Vec3 projectilePosition, Vec3 surfacePosition) {
            super(target, projectilePosition);
            this.surfacePosition = surfacePosition;
        }

        public Vec3 surfacePosition() {
            return surfacePosition;
        }
    }

    private static OrientedBox translate(OrientedBox box, Vec3 movement) {
        return box.move(movement);
    }

    private static AABB sweptBounds(OrientedBox start, OrientedBox end) {
        double radius = Math.max(start.halfExtents().length(), end.halfExtents().length());
        return new AABB(start.center(), end.center()).inflate(radius + 1.0E-7);
    }
}
