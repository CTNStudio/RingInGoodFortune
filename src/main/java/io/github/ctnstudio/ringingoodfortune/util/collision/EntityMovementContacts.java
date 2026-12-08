package io.github.ctnstudio.ringingoodfortune.util.collision;

import io.github.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.FireworkCarrierEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.firework.SimpleFireworkEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownFirecracker;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class EntityMovementContacts {
    private static final double EPSILON = 1.0E-7;
    private static final double PACKET_INSET = 1.0E-5F;
    private static final double UPWARD_SLOPE_RATIO = 0.5;
    private static final int MAX_SLIDE_ITERATIONS = 3;

    private EntityMovementContacts() {
    }

    public static List<VoxelShape> ordinaryShapes(Level level, Entity mover, AABB box) {
        if (mover instanceof PhysicsPropEntity || box.getSize() < EPSILON) {
            return List.of();
        }
        return level.getEntities(mover, box.inflate(EPSILON), target -> !(target instanceof PhysicsPropEntity)
                        && EntitySelector.NO_SPECTATORS.test(target) && mover.canCollideWith(target))
                .stream().map(target -> Shapes.create(target.getBoundingBox())).toList();
    }

    public static boolean enabled(Entity mover) {
        return mover instanceof PhysicsPropEntity || BasinHeadLandingEvents.hasProps(mover.level());
    }

    public static List<OrientedBox> find(Entity mover, Vec3 motion, AABB box) {
        OrientedBox moving = at(mover, box);
        AABB swept = moving.bounds().expandTowards(motion).expandTowards(0.0, mover.maxUpStep(), 0.0).inflate(EPSILON);
        List<OrientedBox> contacts = new ArrayList<>();
        if (mover instanceof PhysicsPropEntity) {
            for (Entity target : mover.level().getEntities(mover, swept,
                    target -> !(target instanceof PhysicsPropEntity) && canCollide(mover, target))) {
                contacts.add(OrientedBox.fromAabb(target.getBoundingBox()));
            }
        }
        for (PhysicsPropEntity target : BasinHeadLandingEvents.nearby(mover.level(), swept)) {
            if (canCollide(mover, target)) {
                contacts.addAll(EntityContactBoxes.at(target).parts());
            }
        }
        return contacts;
    }

    public static boolean hasNewPropCollision(Entity mover, AABB newBox, AABB oldBox) {
        AABB inset = newBox.deflate(PACKET_INSET);
        OrientedBox current = OrientedBox.fromAabb(inset);
        OrientedBox previous = OrientedBox.fromAabb(oldBox.deflate(PACKET_INSET));
        for (PhysicsPropEntity target : BasinHeadLandingEvents.nearby(mover.level(), inset)) {
            if (canCollide(mover, target)) {
                OrientedBox contact = EntityContactBoxes.at(target);
                if (current.intersects(contact) && !previous.intersects(contact)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static Vec3 clipHollowPropMotion(PhysicsPropEntity mover, Vec3 travel) {
        OrientedBox moving = EntityContactBoxes.at(mover);
        AABB swept = moving.bounds().expandTowards(travel).inflate(EPSILON);
        double vertical = travel.y;
        double horizontal = 1.0;
        List<OrientedBox> targets = new ArrayList<>();
        if (moving.isHollow()) {
            for (Entity target : mover.level().getEntities(mover, swept,
                    candidate -> !(candidate instanceof PhysicsPropEntity) && canCollide(mover, candidate))) {
                targets.add(OrientedBox.fromAabb(target.getBoundingBox()));
            }
        }
        for (PhysicsPropEntity target : BasinHeadLandingEvents.nearby(mover.level(), swept)) {
            if (target == mover || !(moving.isHollow() || target instanceof FlyingBasinEntity)
                    || target.hasTopSupport(mover)
                    || (!mover.hasTopSupport(target) && !canCollide(mover, target))) {
                continue;
            }
            targets.addAll(EntityContactBoxes.at(target).parts());
        }
        if (targets.isEmpty()) {
            return travel;
        }
        if (vertical > 0.0) {
            Vec3 up = new Vec3(0.0, vertical, 0.0);
            for (OrientedBox part : moving.parts()) {
                for (OrientedBox target : targets) {
                    vertical = Math.min(vertical, travel.y * enteringFraction(part, target, up));
                }
            }
        }
        Vec3 across = new Vec3(travel.x, 0.0, travel.z);
        if (across.lengthSqr() > 0.0) {
            for (OrientedBox part : moving.move(new Vec3(0.0, vertical, 0.0)).parts()) {
                AABB partBounds = part.bounds();
                for (OrientedBox target : targets) {
                    AABB targetBounds = target.bounds();
                    if (partBounds.minY < targetBounds.maxY - EPSILON && partBounds.maxY > targetBounds.minY + EPSILON) {
                        horizontal = Math.min(horizontal, enteringFraction(part, target, across));
                    }
                }
            }
        }
        return new Vec3(travel.x * horizontal, vertical, travel.z * horizontal);
    }

    private static double enteringFraction(OrientedBox moving, OrientedBox target, Vec3 travel) {
        double hit = moving.sweep(target, travel);
        if (hit > 0.0) {
            return Math.min(hit, 1.0);
        }
        Vec3 separation = moving.minimumTranslationVector(target);
        if (separation == null) {
            separation = moving.move(travel.normalize().scale(1.0E-5)).minimumTranslationVector(target);
        }
        return separation != null && separation.dot(travel) < 0.0 ? 0.0 : 1.0;
    }

    public static float[] stepHeights(Entity mover, AABB box, float maxStep, float deltaY,
                                      float[] vanilla, List<OrientedBox> contacts) {
        OrientedBox moving = at(mover, box);
        double bottom = moving.bounds().minY;
        float[] merged = Arrays.copyOf(vanilla, vanilla.length + contacts.size());
        int count = vanilla.length;
        for (OrientedBox contact : contacts) {
            double topY = actualContactTopY(moving, contact);
            double rise = topY - bottom;
            if (rise >= 0.0 && rise <= maxStep && rise > deltaY) {
                float rounded = (float) rise;
                merged[count++] = rounded < rise ? Math.nextUp(rounded) : rounded;
            }
        }
        Arrays.sort(merged, 0, count);
        int unique = 0;
        for (int index = 0; index < count; index++) {
            if (unique == 0 || merged[index] != merged[unique - 1]) {
                merged[unique++] = merged[index];
            }
        }
        return Arrays.copyOf(merged, unique);
    }

    private static double actualContactTopY(OrientedBox moving, OrientedBox contact) {
        AABB movingBounds = moving.bounds();
        AABB contactBounds = contact.bounds();
        double clampedX = Math.max(contactBounds.minX, Math.min(moving.center().x, contactBounds.maxX));
        double clampedZ = Math.max(contactBounds.minZ, Math.min(moving.center().z, contactBounds.maxZ));
        double probeBottom = contactBounds.maxY + 0.05;
        double probeOffsetY = probeBottom - movingBounds.minY;
        OrientedBox probe = translate(moving, new Vec3(
                clampedX - moving.center().x, probeOffsetY, clampedZ - moving.center().z));
        double span = (contactBounds.maxY - contactBounds.minY) + 0.1;
        Vec3 down = new Vec3(0.0, -span, 0.0);
        double hit = probe.sweep(contact, down);
        if (Double.isFinite(hit) && hit >= 0.0 && hit <= 1.0) {
            return probeBottom + down.y * hit;
        }
        return contactBounds.maxY;
    }

    public static Vec3 clip(Entity mover, Vec3 motion, AABB startBox, List<VoxelShape> shapes, List<OrientedBox> contacts) {
        OrientedBox moving = at(mover, startBox);
        double vertical = clipVertical(motion.y, startBox, shapes, moving, contacts);
        Vec3 rise = new Vec3(0.0, vertical, 0.0);
        AABB box = startBox.move(rise);
        moving = translate(moving, rise);

        double dx = motion.x;
        double dz = motion.z;
        if (dx != 0.0 || dz != 0.0) {
            boolean zFirst = Math.abs(dx) < Math.abs(dz);
            if (zFirst) {
                dz = Shapes.collide(Axis.Z, box, shapes, dz);
                dx = Shapes.collide(Axis.X, box.move(0.0, 0.0, dz), shapes, dx);
            } else {
                dx = Shapes.collide(Axis.X, box, shapes, dx);
                dz = Shapes.collide(Axis.Z, box.move(dx, 0.0, 0.0), shapes, dz);
            }
        }

        double clippedX = dx;
        double clippedZ = dz;
        double liftY = 0.0;
        double maxStep = mover.maxUpStep();
        for (int iter = 0; iter < MAX_SLIDE_ITERATIONS; iter++) {
            boolean adjusted = false;
            OrientedBox trial = translate(moving, new Vec3(dx, liftY, dz));
            for (OrientedBox target : contacts) {
                Vec3 mtv = trial.minimumTranslationVector(target);
                if (mtv == null) {
                    continue;
                }
                double mtvLen = mtv.length();
                if (mtvLen <= EPSILON) {
                    continue;
                }

                if (mtv.y > UPWARD_SLOPE_RATIO * mtvLen) {
                    double slopeLift = (mtvLen * mtvLen) / mtv.y;
                    double allowedLift = Shapes.collide(Axis.Y, box.move(dx, liftY, dz), shapes, slopeLift);
                    if (allowedLift >= slopeLift - EPSILON) {
                        liftY += slopeLift;
                        trial = translate(moving, new Vec3(dx, liftY, dz));
                        adjusted = true;
                        continue;
                    }
                } else if (mtv.y >= -UPWARD_SLOPE_RATIO * mtvLen && maxStep > 0.0) {
                    double topY = actualContactTopY(trial, target);
                    double stepRise = topY - trial.bounds().minY;
                    if (stepRise > 0.0 && liftY + stepRise <= maxStep + EPSILON) {
                        double allowedStep = Shapes.collide(Axis.Y, box.move(dx, liftY, dz), shapes, stepRise);
                        OrientedBox stepped = translate(trial, new Vec3(0.0, stepRise + EPSILON, 0.0));
                        if (allowedStep >= stepRise - EPSILON && !stepped.intersects(target)) {
                            liftY += stepRise;
                            trial = translate(moving, new Vec3(dx, liftY, dz));
                            adjusted = true;
                            continue;
                        }
                    }
                }

                if (mtv.x != 0.0 || mtv.z != 0.0) {
                    dx += mtv.x;
                    dz += mtv.z;
                    AABB liftedBox = box.move(0.0, liftY, 0.0);
                    boolean zFirst = Math.abs(dx) < Math.abs(dz);
                    if (zFirst) {
                        dz = Shapes.collide(Axis.Z, liftedBox, shapes, dz);
                        dx = Shapes.collide(Axis.X, liftedBox.move(0.0, 0.0, dz), shapes, dx);
                    } else {
                        dx = Shapes.collide(Axis.X, liftedBox, shapes, dx);
                        dz = Shapes.collide(Axis.Z, liftedBox.move(dx, 0.0, 0.0), shapes, dz);
                    }
                    trial = translate(moving, new Vec3(dx, liftY, dz));
                    adjusted = true;
                }
            }
            if (!adjusted) {
                break;
            }
        }

        Vec3 result = new Vec3(dx, vertical + liftY, dz);
        if (liftY == 0.0 && dx == clippedX && dz == clippedZ) {
            return result;
        }
        AABB swept = startBox.expandTowards(result);
        return Entity.collideBoundingBox(mover, result, startBox, mover.level(), ordinaryShapes(mover.level(), mover, swept));
    }

    private static double clipVertical(double delta, AABB box, List<VoxelShape> shapes,
                                       OrientedBox moving, List<OrientedBox> contacts) {
        double clipped = delta == 0.0 ? 0.0 : Shapes.collide(Axis.Y, box, shapes, delta);
        if (clipped == 0.0) {
            return 0.0;
        }
        Vec3 travel = new Vec3(0.0, clipped, 0.0);
        double fraction = 1.0;
        AABB movingBounds = moving.bounds();
        for (OrientedBox target : contacts) {
            double hit = moving.sweep(target, travel);
            if (hit >= fraction) {
                continue;
            }
            AABB targetBounds = target.bounds();
            if (clipped < 0.0 && (hit > 0.0 || movingBounds.minY >= targetBounds.maxY - 0.18)) {
                fraction = Math.min(fraction, hit);
                continue;
            }
            if (clipped > 0.0 && (hit > 0.0 || movingBounds.maxY <= targetBounds.minY + 0.18)) {
                fraction = Math.min(fraction, hit);
                continue;
            }
            if (hit == 0.0) {
                Vec3 mtv = moving.minimumTranslationVector(target);
                if (mtv != null && mtv.y * clipped < -EPSILON) {
                    fraction = 0.0;
                }
            }
        }
        return clipped * fraction;
    }

    private static OrientedBox at(Entity mover, AABB box) {
        return mover instanceof PhysicsPropEntity
                ? translate(EntityContactBoxes.at(mover), box.getCenter().subtract(mover.getBoundingBox().getCenter()))
                : OrientedBox.fromAabb(box);
    }

    private static OrientedBox translate(OrientedBox box, Vec3 offset) {
        return box.move(offset);
    }

    public static boolean yieldsToOrdinaryEntities(PhysicsPropEntity prop) {
        return prop instanceof ThrownFirecracker || prop instanceof SimpleFireworkEntity || prop instanceof FireworkCarrierEntity;
    }

    public static boolean canCollide(Entity mover, Entity target) {
        return canCollide(mover, target, false);
    }

    public static boolean canWakeSleepingProp(Entity mover, PhysicsPropEntity target) {
        return !target.isGluedTo(mover)
                && (!(mover instanceof PhysicsPropEntity prop) || !prop.isGluedTo(target))
                && canCollide(mover, target, true);
    }

    private static boolean canCollide(Entity mover, Entity target, boolean sleepingContact) {
        if ((mover instanceof PhysicsPropEntity prop && prop.hasTopSupport(target))
                || (target instanceof PhysicsPropEntity supported && supported.hasTopSupport(mover))) {
            return false;
        }
        if (mover instanceof PrimedTnt tnt && target instanceof FlyingBasinEntity basin && basin.isSupportedByTnt(tnt)) {
            return false;
        }
        if (mover instanceof FlyingBasinEntity basin && target instanceof PrimedTnt tnt && basin.isSupportedByTnt(tnt)) {
            return false;
        }
        if (target instanceof PhysicsPropEntity prop) {
            if (!(mover instanceof PhysicsPropEntity) && (prop.isGluedTo(mover)
                    || !sleepingContact && (yieldsToOrdinaryEntities(prop)
                    || mover instanceof Player && !(prop instanceof FlyingBasinEntity)))) {
                return false;
            }
            return mover != target && EntitySelector.NO_SPECTATORS.test(target)
                    && prop.participatesInObbContact() && !mover.isPassengerOfSameVehicle(prop);
        }
        return mover != target && EntitySelector.NO_SPECTATORS.test(target) && mover.canCollideWith(target);
    }
}
