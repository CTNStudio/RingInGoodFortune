package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.events.EntityMotionEvents;
import java.util.LinkedHashSet;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
                nearest = new EntityHitResult(target, start.add(movement.scale(fraction)));
            }
        }
        return nearest == null ? block : nearest;
    }

    private static OrientedBox translate(OrientedBox box, Vec3 movement) {
        return new OrientedBox(box.center().add(movement), box.halfExtents(), box.axisX(), box.axisY(), box.axisZ());
    }

    private static AABB sweptBounds(OrientedBox start, OrientedBox end) {
        double radius = Math.max(start.halfExtents().length(), end.halfExtents().length());
        return new AABB(start.center(), end.center()).inflate(radius + 1.0E-7);
    }
}
